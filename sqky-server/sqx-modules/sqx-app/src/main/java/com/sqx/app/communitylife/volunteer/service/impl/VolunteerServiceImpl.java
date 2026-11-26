package com.sqx.app.communitylife.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitylife.volunteer.db.service.IVolunteerActivityService;
import com.sqx.app.communitylife.volunteer.db.service.IVolunteerApplyService;
import com.sqx.app.communitylife.volunteer.domain.bo.*;
import com.sqx.app.communitylife.volunteer.domain.entity.VolunteerActivity;
import com.sqx.app.communitylife.volunteer.domain.entity.VolunteerApply;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerActivityVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerApplyVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerStatsVo;
import com.sqx.app.communitylife.volunteer.service.VolunteerService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.marketing.points.service.PointsAccountService;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class VolunteerServiceImpl implements VolunteerService {

    private static final String CONFIG_VOLUNTEER_POINTS_RATE = "biz_volunteer_points_rate";
    private static final int DEFAULT_VOLUNTEER_POINTS_RATE = 10;

    @Resource
    private IVolunteerActivityService iVolunteerActivityService;
    @Resource
    private IVolunteerApplyService iVolunteerApplyService;
    @Resource
    private IUserService iUserService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private PointsAccountService pointsAccountService;

    @Override
    public VolunteerStatsVo stats(Long userId) {
        List<VolunteerApply> applies = iVolunteerApplyService.list(new QueryWrapper<VolunteerApply>().lambda()
                .eq(VolunteerApply::getUserId, userId)
                .eq(VolunteerApply::getStatus, 1)
                .eq(VolunteerApply::getCheckinStatus, 2));
        BigDecimal totalHours = applies.stream()
                .map(VolunteerApply::getServiceHours)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        VolunteerStatsVo vo = new VolunteerStatsVo();
        vo.setTotalHours(totalHours);
        vo.setActivityCount(applies.size());
        vo.setPointsPerHour(resolveVolunteerPointsRate());
        return vo;
    }

    @Override
    public AppPageVo<VolunteerActivityVo> appActivities(Integer page, Integer limit, Long userId, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        if (communityId == null) {
            return AppPageVo.of(java.util.Collections.emptyList(), 0L, pageNum, size);
        }
        Page<VolunteerActivity> p = new Page<>(pageNum, size);
        QueryWrapper<VolunteerActivity> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(VolunteerActivity::getState, 1)
                .ne(VolunteerActivity::getStatus, 3)
                .eq(VolunteerActivity::getCommunityId, communityId)
                .orderByAsc(VolunteerActivity::getSort)
                .orderByDesc(VolunteerActivity::getStartTime);
        IPage<VolunteerActivity> entityPage = iVolunteerActivityService.page(p, qw);
        List<VolunteerActivityVo> list = entityPage.getRecords().stream()
                .map(a -> toAppVo(a, userId))
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public VolunteerActivityVo appDetail(String activityCode, Long userId) {
        VolunteerActivity activity = getByCode(activityCode);
        if (activity == null || !Objects.equals(activity.getState(), 1)) {
            throw new BizException(AppError.VOLUNTEER_ACTIVITY_NOT_FOUND);
        }
        return toAppVo(activity, userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String apply(VolunteerApplyBo bo, Long userId) {
        VolunteerActivity activity = getByCode(bo.getActivityCode());
        if (activity == null || !Objects.equals(activity.getState(), 1)) {
            throw new BizException(AppError.VOLUNTEER_ACTIVITY_NOT_FOUND);
        }
        assertCommunityAccess(activity, userId);
        assertNotServiceStaff(userId);
        if (resolveVolunteerStatus(activity) == 3) {
            throw new BizException("活动已结束，无法报名");
        }
        if (activity.getMaxCount() != null && activity.getMaxCount() > 0
                && activity.getRegisteredCount() != null
                && activity.getRegisteredCount() >= activity.getMaxCount()) {
            throw new BizException("活动名额已满");
        }
        long exists = iVolunteerApplyService.count(new QueryWrapper<VolunteerApply>().lambda()
                .eq(VolunteerApply::getActivityId, activity.getId())
                .eq(VolunteerApply::getUserId, userId)
                .eq(VolunteerApply::getStatus, 1));
        if (exists > 0) {
            throw new BizException(AppError.VOLUNTEER_ALREADY_APPLIED);
        }
        UserEntity user = iUserService.getById(userId);
        String checkinCode = genCheckinCode();
        VolunteerApply apply = new VolunteerApply();
        apply.setActivityId(activity.getId());
        apply.setActivityCode(activity.getActivityCode());
        apply.setUserId(userId);
        if (user != null) {
            apply.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
            apply.setUserPhone(user.getPhone());
        }
        apply.setCheckinCode(checkinCode);
        apply.setCheckinStatus(0);
        apply.setStatus(1);
        apply.setApplyTime(LocalDateTime.now());
        iVolunteerApplyService.save(apply);

        VolunteerActivity update = new VolunteerActivity();
        update.setId(activity.getId());
        update.setRegisteredCount((activity.getRegisteredCount() == null ? 0 : activity.getRegisteredCount()) + 1);
        if (activity.getMaxCount() != null && activity.getMaxCount() > 0
                && update.getRegisteredCount() >= activity.getMaxCount()) {
            update.setStatus(2);
        }
        iVolunteerActivityService.updateById(update);

        notificationTemplateService.sendVolunteerApplySuccess(
                userId, activity.getActivityCode(), activity.getTitle(), checkinCode);
        return checkinCode;
    }

    @Override
    public AppPageVo<VolunteerApplyVo> myRecords(Long userId, Integer page, Integer limit) {
        long pageNum = page == null || page < 1 ? 1L : page.longValue();
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<VolunteerApply> p = new Page<>(pageNum, size);
        IPage<VolunteerApply> entityPage = iVolunteerApplyService.page(p, new QueryWrapper<VolunteerApply>().lambda()
                .eq(VolunteerApply::getUserId, userId)
                .orderByDesc(VolunteerApply::getApplyTime));
        List<VolunteerApplyVo> list = entityPage.getRecords().stream().map(this::toApplyVo)
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public void saveActivity(VolunteerActivitySaveBo bo) {
        String code = StringUtils.isNotBlank(bo.getActivityCode()) ? bo.getActivityCode() : "VA" + GenUtil.genOrderNo();
        long exists = iVolunteerActivityService.count(new QueryWrapper<VolunteerActivity>().lambda()
                .eq(VolunteerActivity::getActivityCode, code));
        if (exists > 0) {
            throw new BizException("活动编码已存在");
        }
        VolunteerActivity entity = new VolunteerActivity();
        BeanUtils.copyProperties(bo, entity);
        entity.setActivityCode(code);
        entity.setRegisteredCount(0);
        entity.setStatus(1);
        entity.setState(1);
        if (entity.getMaxCount() == null) {
            entity.setMaxCount(0);
        }
        if (entity.getServiceHours() == null) {
            entity.setServiceHours(BigDecimal.ZERO);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        iVolunteerActivityService.save(entity);
    }

    @Override
    public void updateActivity(VolunteerActivityUpdateBo bo) {
        VolunteerActivity existing = iVolunteerActivityService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.VOLUNTEER_ACTIVITY_NOT_FOUND);
        }
        VolunteerActivity entity = new VolunteerActivity();
        BeanUtils.copyProperties(bo, entity);
        iVolunteerActivityService.updateById(entity);
    }

    @Override
    public IPage<VolunteerActivityVo> adminActivityPage(VolunteerActivityPageBo bo) {
        Page<VolunteerActivity> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<VolunteerActivity> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getActivityCode()), VolunteerActivity::getActivityCode, bo.getActivityCode())
                .like(StringUtils.isNotBlank(bo.getTitle()), VolunteerActivity::getTitle, bo.getTitle())
                .eq(Objects.nonNull(bo.getStatus()), VolunteerActivity::getStatus, bo.getStatus())
                .eq(Objects.nonNull(bo.getState()), VolunteerActivity::getState, bo.getState())
                .eq(Objects.nonNull(bo.getCommunityId()), VolunteerActivity::getCommunityId, bo.getCommunityId())
                .eq(Objects.nonNull(bo.getPublisherUserId()), VolunteerActivity::getPublisherUserId, bo.getPublisherUserId())
                .orderByAsc(VolunteerActivity::getSort)
                .orderByDesc(VolunteerActivity::getCreateTime);
        return iVolunteerActivityService.page(page, qw).convert(a -> toAppVo(a, null));
    }

    @Override
    public VolunteerActivityVo adminActivityInfo(VolunteerActivityInfoBo bo) {
        VolunteerActivity activity = iVolunteerActivityService.getById(bo.getId());
        if (activity == null) {
            throw new BizException(AppError.VOLUNTEER_ACTIVITY_NOT_FOUND);
        }
        return toAppVo(activity, null);
    }

    @Override
    public void deleteActivity(VolunteerActivityInfoBo bo) {
        iVolunteerActivityService.removeById(bo.getId());
    }

    @Override
    public void endActivity(VolunteerActivityInfoBo bo) {
        VolunteerActivity existing = iVolunteerActivityService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.VOLUNTEER_ACTIVITY_NOT_FOUND);
        }
        if (resolveVolunteerStatus(existing) == 3) {
            throw new BizException("志愿活动已结束");
        }
        VolunteerActivity update = new VolunteerActivity();
        update.setId(existing.getId());
        update.setStatus(3);
        LocalDateTime now = LocalDateTime.now();
        if (existing.getEndTime() == null || existing.getEndTime().isAfter(now)) {
            update.setEndTime(now);
        }
        iVolunteerActivityService.updateById(update);
    }

    @Override
    public IPage<VolunteerApplyVo> adminApplyPage(VolunteerApplyPageBo bo) {
        Page<VolunteerApply> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<VolunteerApply> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getActivityCode()), VolunteerApply::getActivityCode, bo.getActivityCode())
                .like(StringUtils.isNotBlank(bo.getUserPhone()), VolunteerApply::getUserPhone, bo.getUserPhone())
                .eq(Objects.nonNull(bo.getCheckinStatus()), VolunteerApply::getCheckinStatus, bo.getCheckinStatus())
                .orderByDesc(VolunteerApply::getApplyTime);
        if (StringUtils.isNotBlank(bo.getActivityTitle())) {
            List<Long> activityIds = iVolunteerActivityService.list(new QueryWrapper<VolunteerActivity>().lambda()
                            .like(VolunteerActivity::getTitle, bo.getActivityTitle()))
                    .stream().map(VolunteerActivity::getId).collect(Collectors.toList());
            if (activityIds.isEmpty()) {
                return new Page<>();
            }
            qw.lambda().in(VolunteerApply::getActivityId, activityIds);
        }
        return iVolunteerApplyService.page(page, qw).convert(this::toApplyVo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String checkin(VolunteerCheckinBo bo) {
        VolunteerApply apply = iVolunteerApplyService.getOne(new QueryWrapper<VolunteerApply>().lambda()
                .eq(VolunteerApply::getCheckinCode, bo.getCheckinCode())
                .last("LIMIT 1"));
        if (apply == null || !Objects.equals(apply.getStatus(), 1)) {
            throw new BizException(AppError.VOLUNTEER_CHECKIN_INVALID);
        }
        VolunteerActivity activity = iVolunteerActivityService.getById(apply.getActivityId());
        if (activity == null) {
            throw new BizException(AppError.VOLUNTEER_ACTIVITY_NOT_FOUND);
        }
        int resolved = resolveVolunteerStatus(activity);
        if (resolved == 3) {
            throw new BizException("活动已结束，无法核销");
        }
        int status = apply.getCheckinStatus() == null ? 0 : apply.getCheckinStatus();
        if (status == 0) {
            VolunteerApply update = new VolunteerApply();
            update.setId(apply.getId());
            update.setCheckinStatus(1);
            update.setCheckinTime(LocalDateTime.now());
            iVolunteerApplyService.updateById(update);
            notificationTemplateService.sendVolunteerCheckinSuccess(
                    apply.getUserId(), activity.getActivityCode(), activity.getTitle());
            return "签到成功，服务已开始";
        }
        if (status == 1) {
            BigDecimal hours = activity.getServiceHours() == null ? BigDecimal.ZERO : activity.getServiceHours();
            VolunteerApply update = new VolunteerApply();
            update.setId(apply.getId());
            update.setCheckinStatus(2);
            update.setCheckoutTime(LocalDateTime.now());
            update.setServiceHours(hours);
            iVolunteerApplyService.updateById(update);
            int points = grantVolunteerPoints(apply.getUserId(), apply.getId(), hours);
            String hoursText = hours.stripTrailingZeros().toPlainString();
            notificationTemplateService.sendVolunteerCheckoutSuccess(
                    apply.getUserId(), activity.getActivityCode(), activity.getTitle(), hoursText, points);
            return "签退成功，已记入 " + hoursText + " 小时，积分 +" + points;
        }
        throw new BizException("该核销码已完成签退，无需重复操作");
    }

    /** 服务时长 × biz_volunteer_points_rate（默认 10）；幂等按报名 ID */
    private int grantVolunteerPoints(Long userId, Long applyId, BigDecimal hours) {
        if (userId == null || hours == null || hours.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        int pointsDelta = calcRewardPoints(hours);
        if (pointsDelta <= 0) {
            return 0;
        }
        String sourceId = String.valueOf(applyId);
        int changed = pointsAccountService.changePoints(
                userId,
                pointsDelta,
                PointsAccountService.SOURCE_VOLUNTEER_COMPLETE,
                sourceId,
                "志愿服务奖励",
                "志愿服务完成赠送积分 +" + pointsDelta);
        return changed == 0 ? pointsDelta : changed;
    }


    private VolunteerActivity getByCode(String activityCode) {
        if (StringUtils.isBlank(activityCode)) {
            return null;
        }
        return iVolunteerActivityService.getOne(new QueryWrapper<VolunteerActivity>().lambda()
                .eq(VolunteerActivity::getActivityCode, activityCode)
                .last("LIMIT 1"));
    }

    /** 社区员工仅可组织管理，不可作为居民报名 */
    private void assertNotServiceStaff(Long userId) {
        if (userId == null) {
            return;
        }
        UserEntity user = iUserService.getById(userId);
        if (user != null && Objects.equals(user.getIsServiceStaff(), 1)) {
            throw new BizException("社区员工不可报名志愿活动");
        }
    }

    private void assertCommunityAccess(VolunteerActivity activity, Long userId) {
        if (activity.getCommunityId() == null) {
            throw new BizException("该志愿活动未归属社区，无法报名");
        }
        if (userId == null) {
            throw new BizException("请先登录后再报名");
        }
        UserEntity user = iUserService.getById(userId);
        if (user == null || user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再报名本社区志愿活动");
        }
        if (!Objects.equals(user.getCommunityId(), activity.getCommunityId())) {
            throw new BizException("该志愿活动仅限所属社区用户报名");
        }
    }

    private VolunteerActivityVo toAppVo(VolunteerActivity entity, Long userId) {
        VolunteerActivityVo vo = new VolunteerActivityVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setStatus(resolveVolunteerStatus(entity));
        vo.setRewardPoints(calcRewardPoints(entity.getServiceHours()));
        if (userId != null) {
            VolunteerApply apply = iVolunteerApplyService.getOne(new QueryWrapper<VolunteerApply>().lambda()
                    .eq(VolunteerApply::getActivityId, entity.getId())
                    .eq(VolunteerApply::getUserId, userId)
                    .eq(VolunteerApply::getStatus, 1)
                    .last("LIMIT 1"));
            if (apply != null) {
                vo.setHasApplied(true);
                vo.setCheckinCode(apply.getCheckinCode());
                vo.setCheckinStatus(apply.getCheckinStatus());
            } else {
                vo.setHasApplied(false);
            }
        }
        return vo;
    }

    /** 服务时长 × biz_volunteer_points_rate（默认 10） */
    private int calcRewardPoints(BigDecimal hours) {
        if (hours == null || hours.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        int rate = resolveVolunteerPointsRate();
        return hours.multiply(BigDecimal.valueOf(rate)).intValue();
    }

    private int resolveVolunteerPointsRate() {
        String config = ConfigUtil.getConfigValueOrDefault(CONFIG_VOLUNTEER_POINTS_RATE);
        if (StringUtils.isBlank(config)) {
            return DEFAULT_VOLUNTEER_POINTS_RATE;
        }
        try {
            int rate = Integer.parseInt(config.trim());
            return rate > 0 ? rate : DEFAULT_VOLUNTEER_POINTS_RATE;
        } catch (Exception e) {
            return DEFAULT_VOLUNTEER_POINTS_RATE;
        }
    }

    /**
     * 有效状态：超过结束时间视为已结束；名额满视为已满。
     * 不依赖员工手动改状态。
     */
    private int resolveVolunteerStatus(VolunteerActivity entity) {
        if (entity.getEndTime() != null && entity.getEndTime().isBefore(LocalDateTime.now())) {
            return 3;
        }
        if (entity.getStatus() != null && entity.getStatus() == 3) {
            return 3;
        }
        if (entity.getMaxCount() != null && entity.getMaxCount() > 0
                && entity.getRegisteredCount() != null
                && entity.getRegisteredCount() >= entity.getMaxCount()) {
            return 2;
        }
        if (entity.getStatus() != null && entity.getStatus() == 2) {
            return 2;
        }
        return entity.getStatus() == null ? 1 : entity.getStatus();
    }

    private VolunteerApplyVo toApplyVo(VolunteerApply apply) {
        VolunteerApplyVo vo = new VolunteerApplyVo();
        BeanUtils.copyProperties(apply, vo);
        VolunteerActivity activity = iVolunteerActivityService.getById(apply.getActivityId());
        if (activity != null) {
            vo.setActivityTitle(activity.getTitle());
            vo.setCover(activity.getCover());
            if (StringUtils.isBlank(vo.getActivityCode())) {
                vo.setActivityCode(activity.getActivityCode());
            }
            if (vo.getServiceHours() == null) {
                vo.setServiceHours(activity.getServiceHours());
            }
            vo.setRewardPoints(calcRewardPoints(
                    vo.getServiceHours() != null ? vo.getServiceHours() : activity.getServiceHours()));
        }
        if (apply.getUserId() != null) {
            UserEntity user = iUserService.getById(apply.getUserId());
            if (user != null) {
                vo.setUserAvatar(user.getAvatar());
                if (StringUtils.isBlank(vo.getUserName())) {
                    vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
                }
                if (StringUtils.isBlank(vo.getUserPhone())) {
                    vo.setUserPhone(user.getPhone());
                }
            }
        }
        if (Objects.equals(apply.getStatus(), 2)) {
            vo.setStatusName("已取消");
        } else if (Objects.equals(apply.getCheckinStatus(), 2)) {
            vo.setStatusName("已完成");
        } else if (Objects.equals(apply.getCheckinStatus(), 1)) {
            vo.setStatusName("服务中");
        } else {
            vo.setStatusName("已报名");
        }
        return vo;
    }

    private String genCheckinCode() {
        Random random = new Random();
        for (int i = 0; i < 10; i++) {
            String code = String.format("%06d", random.nextInt(1_000_000));
            long count = iVolunteerApplyService.count(new QueryWrapper<VolunteerApply>().lambda()
                    .eq(VolunteerApply::getCheckinCode, code));
            if (count == 0) {
                return code;
            }
        }
        return String.valueOf(System.currentTimeMillis() % 1_000_000);
    }
}
