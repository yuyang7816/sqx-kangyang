package com.sqx.app.marketing.member.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.marketing.member.db.service.IMemberLevelService;
import com.sqx.app.marketing.member.domain.bo.*;
import com.sqx.app.marketing.member.domain.entity.MemberLevel;
import com.sqx.app.marketing.member.domain.vo.MemberBenefitsVo;
import com.sqx.app.marketing.member.domain.vo.MemberInfoVo;
import com.sqx.app.marketing.member.domain.vo.MemberLevelVo;
import com.sqx.app.marketing.member.domain.vo.GrowthWayVo;
import com.sqx.app.marketing.member.service.MemberService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class MemberServiceImpl implements MemberService {

    @Resource
    private IUserService iUserService;
    @Resource
    private IMemberLevelService iMemberLevelService;

    @Override
    public Map<String, Object> appInfo(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        List<MemberLevel> levels = loadLevels();
        int growth = user.getGrowthValue() == null ? 0 : user.getGrowthValue();
        MemberLevel current = resolveLevel(levels, growth);
        MemberLevel next = resolveNextLevel(levels, current);

        MemberInfoVo memberInfo = new MemberInfoVo();
        memberInfo.setGrowth(growth);
        memberInfo.setPoints(user.getPoints() == null ? 0 : user.getPoints());
        memberInfo.setLevelName(current == null ? "银牌康养会员" : current.getLevelName());
        memberInfo.setNextLevelName(next == null ? null : next.getLevelName());
        memberInfo.setNextGrowth(next == null ? null : next.getMinGrowth());
        memberInfo.setIsVip(Objects.equals(user.getIsVip(), 1));
        memberInfo.setVipExpireText(buildVipExpireText(user));

        Map<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("nickname", user.getUserName());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("phone", user.getPhone());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userInfo", userInfo);
        data.put("memberInfo", memberInfo);
        return data;
    }

    @Override
    public MemberBenefitsVo appBenefits(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        List<MemberLevel> levels = loadLevels();
        int growth = user.getGrowthValue() == null ? 0 : user.getGrowthValue();
        MemberLevel current = resolveLevel(levels, growth);

        MemberBenefitsVo vo = new MemberBenefitsVo();
        vo.setGrowth(growth);
        vo.setLevelName(current == null ? "银牌康养会员" : current.getLevelName());
        vo.setLevels(buildLevelItems(levels));
        vo.setBenefits(parseBenefits(current));
        vo.setObtainWays(buildObtainWays());
        return vo;
    }

    @Override
    public void saveLevel(MemberLevelSaveBo bo) {
        if (StringUtils.isBlank(bo.getLevelName())) {
            throw new BizException("等级名称不能为空");
        }
        if (StringUtils.isBlank(bo.getLevelCode())) {
            bo.setLevelCode("LV" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        long exists = iMemberLevelService.count(new QueryWrapper<MemberLevel>().lambda()
                .eq(MemberLevel::getLevelCode, bo.getLevelCode()));
        if (exists > 0) {
            throw new BizException("等级编码已存在");
        }
        MemberLevel entity = new MemberLevel();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iMemberLevelService.save(entity);
    }

    @Override
    public IPage<MemberLevelVo> adminLevelPage(MemberLevelPageBo bo) {
        Page<MemberLevel> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<MemberLevel> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getLevelCode())) {
            qw.lambda().like(MemberLevel::getLevelCode, bo.getLevelCode());
        }
        if (StringUtils.isNotBlank(bo.getLevelName())) {
            qw.lambda().like(MemberLevel::getLevelName, bo.getLevelName());
        }
        if (bo.getStatus() != null) {
            qw.lambda().eq(MemberLevel::getStatus, bo.getStatus());
        }
        qw.lambda().orderByAsc(MemberLevel::getSort);
        return iMemberLevelService.page(page, qw).convert(this::toLevelVo);
    }

    @Override
    public MemberLevelVo adminLevelInfo(MemberLevelInfoBo bo) {
        MemberLevel entity = iMemberLevelService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toLevelVo(entity);
    }

    @Override
    public void updateLevel(MemberLevelUpdateBo bo) {
        MemberLevel entity = iMemberLevelService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        BeanUtils.copyProperties(bo, entity);
        iMemberLevelService.updateById(entity);
    }

    @Override
    public void deleteLevel(MemberLevelInfoBo bo) {
        iMemberLevelService.removeById(bo.getId());
    }

    private List<MemberLevel> loadLevels() {
        return iMemberLevelService.list(new QueryWrapper<MemberLevel>().lambda()
                .eq(MemberLevel::getStatus, 1)
                .orderByAsc(MemberLevel::getSort));
    }

    private MemberLevel resolveLevel(List<MemberLevel> levels, int growth) {
        MemberLevel matched = null;
        for (MemberLevel level : levels) {
            int min = level.getMinGrowth() == null ? 0 : level.getMinGrowth();
            Integer max = level.getMaxGrowth();
            if (growth >= min && (max == null || growth <= max)) {
                matched = level;
            }
        }
        return matched;
    }

    private MemberLevel resolveNextLevel(List<MemberLevel> levels, MemberLevel current) {
        if (current == null || levels.isEmpty()) {
            return levels.isEmpty() ? null : levels.get(0);
        }
        boolean found = false;
        for (MemberLevel level : levels) {
            if (found) {
                return level;
            }
            if (Objects.equals(level.getId(), current.getId())) {
                found = true;
            }
        }
        return null;
    }

    private List<MemberBenefitsVo.LevelItemVo> buildLevelItems(List<MemberLevel> levels) {
        List<MemberBenefitsVo.LevelItemVo> items = new ArrayList<>();
        for (MemberLevel level : levels) {
            MemberBenefitsVo.LevelItemVo item = new MemberBenefitsVo.LevelItemVo();
            item.setName(level.getLevelName());
            item.setIcon(level.getIcon());
            item.setThreshold(level.getMinGrowth());
            if (level.getMaxGrowth() == null) {
                item.setRange(level.getMinGrowth() + "+");
            } else {
                item.setRange(level.getMinGrowth() + "-" + level.getMaxGrowth());
            }
            items.add(item);
        }
        return items;
    }

    private List<Map<String, Object>> parseBenefits(MemberLevel level) {
        if (level == null || StringUtils.isBlank(level.getBenefitsJson())) {
            return Collections.emptyList();
        }
        return JSON.parseObject(level.getBenefitsJson(), new TypeReference<List<Map<String, Object>>>() {
        });
    }

    private String buildVipExpireText(UserEntity user) {
        if (!Objects.equals(user.getIsVip(), 1)) {
            return null;
        }
        if (user.getUserType() != null && user.getUserType() == 2) {
            return "VIP会员有效";
        }
        return "VIP会员有效";
    }

    /** 成长值获取途径（与 biz_order_growth_rate 等配置对齐） */
    private List<GrowthWayVo> buildObtainWays() {
        int orderRate = parseIntConfig("biz_order_growth_rate", 1);
        List<GrowthWayVo> ways = new ArrayList<>();
        ways.add(growthWay("消费满1元", orderRate, "bag", "#1DB954", "确认收货后赠送"));
        ways.add(growthWay("每日签到", 5, "calendar", "#FF6B00", "每日一次"));
        ways.add(growthWay("报名活动", 10, "flag", "#7B68EE", "每次活动"));
        ways.add(growthWay("完成健康测评", 20, "heart-fill", "#FF4081", "每月一次"));
        ways.add(growthWay("邀请好友注册", 50, "share", "#00BCD4", "每人一次"));
        return ways;
    }

    private GrowthWayVo growthWay(String action, int growth, String icon, String bgColor, String tip) {
        GrowthWayVo vo = new GrowthWayVo();
        vo.setAction(action);
        vo.setGrowth(growth);
        vo.setIcon(icon);
        vo.setBgColor(bgColor);
        vo.setTip(tip);
        return vo;
    }

    private int parseIntConfig(String key, int defaultVal) {
        String config = ConfigUtil.getConfigValueOrDefault(key);
        if (StringUtils.isBlank(config)) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(config.trim());
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private MemberLevelVo toLevelVo(MemberLevel entity) {
        MemberLevelVo vo = new MemberLevelVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
