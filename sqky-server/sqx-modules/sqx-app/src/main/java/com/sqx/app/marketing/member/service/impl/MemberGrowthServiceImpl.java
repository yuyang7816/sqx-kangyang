package com.sqx.app.marketing.member.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.marketing.member.db.service.IGrowthLogService;
import com.sqx.app.marketing.member.db.service.IMemberLevelService;
import com.sqx.app.marketing.member.domain.bo.*;
import com.sqx.app.marketing.member.domain.entity.GrowthLog;
import com.sqx.app.marketing.member.domain.entity.MemberLevel;
import com.sqx.app.marketing.member.domain.vo.MemberBenefitsVo;
import com.sqx.app.marketing.member.domain.vo.MemberInfoVo;
import com.sqx.app.marketing.member.domain.vo.MemberLevelVo;
import com.sqx.app.marketing.member.service.MemberGrowthService;
import com.sqx.app.marketing.member.service.MemberService;
import com.sqx.app.marketing.points.service.PointsAccountService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Service
public class MemberGrowthServiceImpl implements MemberGrowthService {

    @Resource
    private IGrowthLogService iGrowthLogService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IMemberLevelService iMemberLevelService;
    @Resource
    private PointsAccountService pointsAccountService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantOnOrderConfirm(MallOrder order) {
        if (order == null || order.getUserId() == null || order.getPayAmount() == null) {
            return;
        }
        long exists = iGrowthLogService.count(new QueryWrapper<GrowthLog>().lambda()
                .eq(GrowthLog::getUserId, order.getUserId())
                .eq(GrowthLog::getSourceType, "order_confirm")
                .eq(GrowthLog::getSourceId, order.getOrderNo()));
        if (exists > 0) {
            return;
        }

        int growthRate = parseRate("biz_order_growth_rate", 1);
        int pointsRate = parseRate("biz_order_points_rate", 1);
        int growthDelta = order.getPayAmount().multiply(BigDecimal.valueOf(growthRate)).intValue();
        int pointsDelta = order.getPayAmount().multiply(BigDecimal.valueOf(pointsRate)).intValue();
        if (growthDelta <= 0 && pointsDelta <= 0) {
            return;
        }

        UserEntity user = iUserService.getById(order.getUserId());
        if (user == null) {
            return;
        }

        int newGrowth = (user.getGrowthValue() == null ? 0 : user.getGrowthValue()) + growthDelta;
        MemberLevel matched = matchLevel(newGrowth);

        UserEntity update = new UserEntity();
        update.setUserId(user.getUserId());
        update.setGrowthValue(newGrowth);
        if (matched != null) {
            update.setMemberLevel(matched.getSort());
        }
        iUserService.updateById(update);

        if (growthDelta > 0) {
            GrowthLog log = new GrowthLog();
            log.setUserId(order.getUserId());
            log.setGrowthValue(growthDelta);
            log.setSourceType("order_confirm");
            log.setSourceId(order.getOrderNo());
            log.setRemark("订单确认收货赠送成长值");
            iGrowthLogService.save(log);
        }
        if (pointsDelta > 0) {
            pointsAccountService.changePoints(
                    order.getUserId(),
                    pointsDelta,
                    PointsAccountService.SOURCE_ORDER_CONFIRM,
                    order.getOrderNo(),
                    "购物赠送积分",
                    "订单确认收货赠送积分 +" + pointsDelta);
        }
    }

    private int parseRate(String key, int defaultVal) {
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

    private MemberLevel matchLevel(int growth) {
        List<MemberLevel> levels = iMemberLevelService.list(new QueryWrapper<MemberLevel>().lambda()
                .eq(MemberLevel::getStatus, 1)
                .orderByDesc(MemberLevel::getMinGrowth));
        for (MemberLevel level : levels) {
            int min = level.getMinGrowth() == null ? 0 : level.getMinGrowth();
            Integer max = level.getMaxGrowth();
            if (growth >= min && (max == null || growth <= max)) {
                return level;
            }
        }
        return null;
    }
}
