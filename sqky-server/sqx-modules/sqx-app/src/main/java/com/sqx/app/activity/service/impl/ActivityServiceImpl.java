package com.sqx.app.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.activity.db.service.IActivityRegistrationService;
import com.sqx.app.activity.db.service.IActivityService;
import com.sqx.app.activity.domain.bo.*;
import com.sqx.app.activity.domain.entity.Activity;
import com.sqx.app.activity.domain.entity.ActivityRegistration;
import com.sqx.app.activity.domain.vo.ActivityParticipantVo;
import com.sqx.app.activity.domain.vo.ActivityRegistrationVo;
import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.activity.domain.vo.HotActivityVo;
import com.sqx.app.activity.service.ActivityService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private IActivityService iActivityService;
    @Resource
    private IActivityRegistrationService iActivityRegistrationService;
    @Resource
    private IUserService iUserService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private DictEnumService dictEnumService;

    @Override
    public void saveInfo(ActivitySaveBo bo) {
        String code = StringUtils.isNotBlank(bo.getActivityCode())
                ? bo.getActivityCode().trim()
                : "ACT" + com.sqx.common.core.utils.GenUtil.genOrderNo();
        long exists = iActivityService.count(new QueryWrapper<Activity>().lambda()
                .eq(Activity::getActivityCode, code));
        if (exists > 0) {
            throw new BizException("活动编码已存在");
        }
        Activity entity = new Activity();
        BeanUtils.copyProperties(bo, entity);
        entity.setActivityCode(code);
        entity.setRegisteredCount(0);
        entity.setState(1);
        if (entity.getMaxCount() == null) {
            entity.setMaxCount(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getHomeRecommend() == null) {
            entity.setHomeRecommend(0);
        }
        iActivityService.save(entity);
    }

    @Override
    public IPage<ActivityVo> pageInfo(ActivityPageBo bo) {
        Page<Activity> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Activity> qw = buildAdminQuery(bo);
        return iActivityService.page(page, qw).convert(entity -> {
            ActivityVo vo = toVo(entity);
            vo.setStatus(resolveActivityStatus(entity));
            return vo;
        });
    }

    @Override
    public ActivityVo info(ActivityInfoBo bo) {
        Activity entity = iActivityService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ActivityVo vo = toVo(entity);
        vo.setStatus(resolveActivityStatus(entity));
        return vo;
    }

    @Override
    public void updateInfo(ActivityUpdateBo bo) {
        Activity existing = iActivityService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Activity entity = new Activity();
        BeanUtils.copyProperties(bo, entity);
        iActivityService.updateById(entity);
    }

    @Override
    public void delete(ActivityInfoBo bo) {
        iActivityService.removeById(bo.getId());
    }

    @Override
    public void endActivity(ActivityInfoBo bo) {
        Activity existing = iActivityService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (resolveActivityStatus(existing) == 3) {
            throw new BizException("活动已结束");
        }
        Activity update = new Activity();
        update.setId(existing.getId());
        update.setStatus(3);
        LocalDateTime now = LocalDateTime.now();
        if (existing.getEndTime() == null || existing.getEndTime().isAfter(now)) {
            update.setEndTime(now);
        }
        iActivityService.updateById(update);
    }

    @Override
    public AppPageVo<ActivityVo> appList(String type, String timeRange, Integer page, Integer limit, Long userId, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        if (communityId == null) {
            return AppPageVo.of(Collections.emptyList(), 0L, (long) pageNum, size);
        }
        Page<Activity> p = new Page<>(pageNum, size);
        QueryWrapper<Activity> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(Activity::getState, 1)
                .eq(StringUtils.isNotBlank(type), Activity::getActivityType, type)
                .eq(Activity::getCommunityId, communityId)
                .orderByAsc(Activity::getSort)
                .orderByDesc(Activity::getStartTime);
        applyTimeRange(qw, timeRange);
        IPage<Activity> entityPage = iActivityService.page(p, qw);
        List<ActivityVo> list = entityPage.getRecords().stream()
                .map(a -> toAppVo(a, userId, false))
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public ActivityVo appDetail(Long id, Long userId) {
        Activity entity = iActivityService.getById(id);
        if (entity == null || !Objects.equals(entity.getState(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toAppVo(entity, userId, true);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void register(Long activityId, Long userId) {
        Activity activity = iActivityService.getById(activityId);
        if (activity == null || !Objects.equals(activity.getState(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (resolveActivityStatus(activity) == 3) {
            throw new BizException("活动已结束，无法报名");
        }
        assertCommunityAccess(activity, userId);
        assertNotServiceStaff(userId);
        if (activity.getMaxCount() != null && activity.getMaxCount() > 0
                && activity.getRegisteredCount() != null
                && activity.getRegisteredCount() >= activity.getMaxCount()) {
            throw new BizException("活动名额已满");
        }
        long exists = iActivityRegistrationService.count(new QueryWrapper<ActivityRegistration>().lambda()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getUserId, userId)
                .eq(ActivityRegistration::getStatus, 1));
        if (exists > 0) {
            throw new BizException("您已报名该活动");
        }

        UserEntity user = iUserService.getById(userId);
        ActivityRegistration reg = new ActivityRegistration();
        reg.setActivityId(activityId);
        reg.setActivityCode(activity.getActivityCode());
        reg.setUserId(userId);
        if (user != null) {
            reg.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
            reg.setUserPhone(user.getPhone());
        }
        reg.setStatus(1);
        reg.setRegisterTime(LocalDateTime.now());
        iActivityRegistrationService.save(reg);

        Activity update = new Activity();
        update.setId(activityId);
        update.setRegisteredCount((activity.getRegisteredCount() == null ? 0 : activity.getRegisteredCount()) + 1);
        if (activity.getMaxCount() != null && activity.getMaxCount() > 0
                && update.getRegisteredCount() >= activity.getMaxCount()) {
            update.setStatus(2);
        }
        iActivityService.updateById(update);

        notificationTemplateService.sendActivityRegisterSuccess(userId, activityId, activity.getTitle());
    }

    @Override
    public AppPageVo<ActivityVo> mine(Long userId, Integer page, Integer limit) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<ActivityRegistration> p = new Page<>(pageNum, size);
        IPage<ActivityRegistration> regPage = iActivityRegistrationService.page(p,
                new QueryWrapper<ActivityRegistration>().lambda()
                        .eq(ActivityRegistration::getUserId, userId)
                        .eq(ActivityRegistration::getStatus, 1)
                        .orderByDesc(ActivityRegistration::getRegisterTime));
        List<ActivityVo> list = new ArrayList<>();
        for (ActivityRegistration reg : regPage.getRecords()) {
            Activity activity = iActivityService.getById(reg.getActivityId());
            if (activity != null) {
                ActivityVo vo = toAppVo(activity, userId, false);
                vo.setHasRegistered(true);
                vo.setRegisterTime(reg.getRegisterTime() != null ? reg.getRegisterTime() : reg.getCreateTime());
                list.add(vo);
            }
        }
        return AppPageVo.of(list, regPage.getTotal(), pageNum, size);
    }

    @Override
    public List<HotActivityVo> hotList(Long communityId) {
        if (communityId == null) {
            return Collections.emptyList();
        }
        List<Activity> activities = iActivityService.list(new QueryWrapper<Activity>().lambda()
                .eq(Activity::getState, 1)
                .eq(Activity::getHomeRecommend, 1)
                .eq(Activity::getCommunityId, communityId)
                .orderByAsc(Activity::getSort)
                .orderByDesc(Activity::getStartTime)
                .last("LIMIT 10"));
        return activities.stream().map(this::toHotVo).collect(Collectors.toList());
    }

    @Override
    public int countRegistering(Long communityId) {
        if (communityId == null) {
            return 0;
        }
        List<Activity> activities = iActivityService.list(new QueryWrapper<Activity>().lambda()
                .eq(Activity::getState, 1)
                .eq(Activity::getCommunityId, communityId));
        return (int) activities.stream()
                .filter(a -> "registering".equals(mapHotStatus(a)))
                .count();
    }

    @Override
    public List<DictItemVo> types() {
        return dictEnumService.activityTypes();
    }

    @Override
    public IPage<ActivityRegistrationVo> registrationPage(ActivityRegistrationPageBo bo) {
        Page<ActivityRegistration> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<ActivityRegistration> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getActivityCode()), ActivityRegistration::getActivityCode, bo.getActivityCode())
                .like(StringUtils.isNotBlank(bo.getUserPhone()), ActivityRegistration::getUserPhone, bo.getUserPhone())
                .orderByDesc(ActivityRegistration::getRegisterTime);
        if (StringUtils.isNotBlank(bo.getActivityTitle())) {
            List<Long> activityIds = iActivityService.list(new QueryWrapper<Activity>().lambda()
                            .like(Activity::getTitle, bo.getActivityTitle()))
                    .stream().map(Activity::getId).collect(Collectors.toList());
            if (activityIds.isEmpty()) {
                return new Page<>();
            }
            qw.lambda().in(ActivityRegistration::getActivityId, activityIds);
        }
        return iActivityRegistrationService.page(page, qw).convert(reg -> {
            ActivityRegistrationVo vo = new ActivityRegistrationVo();
            BeanUtils.copyProperties(reg, vo);
            Activity activity = iActivityService.getById(reg.getActivityId());
            if (activity != null) {
                vo.setActivityTitle(activity.getTitle());
            }
            if (reg.getUserId() != null) {
                UserEntity user = iUserService.getById(reg.getUserId());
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
            return vo;
        });
    }

    private QueryWrapper<Activity> buildAdminQuery(ActivityPageBo bo) {
        QueryWrapper<Activity> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getActivityCode()), Activity::getActivityCode, bo.getActivityCode())
                .like(StringUtils.isNotBlank(bo.getTitle()), Activity::getTitle, bo.getTitle())
                .eq(StringUtils.isNotBlank(bo.getActivityType()), Activity::getActivityType, bo.getActivityType())
                .eq(Objects.nonNull(bo.getStatus()), Activity::getStatus, bo.getStatus())
                .eq(Objects.nonNull(bo.getHomeRecommend()), Activity::getHomeRecommend, bo.getHomeRecommend())
                .eq(Objects.nonNull(bo.getState()), Activity::getState, bo.getState())
                .eq(Objects.nonNull(bo.getCommunityId()), Activity::getCommunityId, bo.getCommunityId())
                .eq(Objects.nonNull(bo.getPublisherUserId()), Activity::getPublisherUserId, bo.getPublisherUserId())
                .orderByAsc(Activity::getSort)
                .orderByDesc(Activity::getCreateTime);
        return qw;
    }

    private void applyTimeRange(QueryWrapper<Activity> qw, String timeRange) {
        if (StringUtils.isBlank(timeRange)) {
            return;
        }
        LocalDate today = LocalDate.now();
        switch (timeRange) {
            case "week": {
                // 本周：周一至周日（当前自然周）
                int dayOfWeek = today.getDayOfWeek().getValue();
                LocalDate monday = today.minusDays(dayOfWeek - 1L);
                LocalDate sunday = monday.plusDays(6);
                qw.lambda()
                        .ge(Activity::getStartTime, monday.atStartOfDay())
                        .le(Activity::getStartTime, sunday.atTime(23, 59, 59));
                break;
            }
            case "month": {
                // 本月：当前年当前自然月 1 日 00:00 ~ 月末 23:59:59
                LocalDate firstDay = today.withDayOfMonth(1);
                LocalDate lastDay = today.withDayOfMonth(today.lengthOfMonth());
                qw.lambda()
                        .ge(Activity::getStartTime, firstDay.atStartOfDay())
                        .le(Activity::getStartTime, lastDay.atTime(23, 59, 59));
                break;
            }
            case "upcoming":
                qw.lambda().ge(Activity::getStartTime, LocalDateTime.now());
                break;
            default:
                break;
        }
    }

    /** 社区员工仅可组织管理，不可作为居民报名 */
    private void assertNotServiceStaff(Long userId) {
        if (userId == null) {
            return;
        }
        UserEntity user = iUserService.getById(userId);
        if (user != null && Objects.equals(user.getIsServiceStaff(), 1)) {
            throw new BizException("社区员工不可报名活动");
        }
    }

    /** 用户须绑定与活动相同的社区；活动或用户未绑定社区均拒绝 */
    private void assertCommunityAccess(Activity activity, Long userId) {
        if (activity.getCommunityId() == null) {
            throw new BizException("该活动未归属社区，无法报名");
        }
        if (userId == null) {
            throw new BizException("请先登录后再报名");
        }
        UserEntity user = iUserService.getById(userId);
        if (user == null || user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再报名本社区活动");
        }
        if (!Objects.equals(user.getCommunityId(), activity.getCommunityId())) {
            throw new BizException("该活动仅限所属社区用户报名");
        }
    }

    private ActivityVo toVo(Activity entity) {
        ActivityVo vo = new ActivityVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private ActivityVo toAppVo(Activity entity, Long userId, boolean withParticipants) {
        ActivityVo vo = toVo(entity);
        vo.setStatus(resolveActivityStatus(entity));
        if (userId != null) {
            long count = iActivityRegistrationService.count(new QueryWrapper<ActivityRegistration>().lambda()
                    .eq(ActivityRegistration::getActivityId, entity.getId())
                    .eq(ActivityRegistration::getUserId, userId)
                    .eq(ActivityRegistration::getStatus, 1));
            vo.setHasRegistered(count > 0);
        }
        if (withParticipants) {
            vo.setParticipants(loadParticipants(entity.getId()));
        }
        return vo;
    }

    /**
     * 有效状态：超过结束时间视为已结束；名额满视为名额紧张。
     * 不依赖员工手动改状态。
     */
    private int resolveActivityStatus(Activity entity) {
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

    private List<ActivityParticipantVo> loadParticipants(Long activityId) {
        List<ActivityRegistration> regs = iActivityRegistrationService.list(new QueryWrapper<ActivityRegistration>().lambda()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getStatus, 1)
                .orderByDesc(ActivityRegistration::getRegisterTime)
                .last("LIMIT 8"));
        return regs.stream().map(r -> {
            ActivityParticipantVo p = new ActivityParticipantVo();
            p.setName(r.getUserName());
            UserEntity user = iUserService.getById(r.getUserId());
            if (user != null) {
                p.setAvatar(user.getAvatar());
            }
            return p;
        }).collect(Collectors.toList());
    }

    private HotActivityVo toHotVo(Activity entity) {
        HotActivityVo vo = new HotActivityVo();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setCover(entity.getCover());
        vo.setStartTime(entity.getStartTime());
        vo.setLocation(entity.getLocation());
        vo.setCount(entity.getRegisteredCount());
        vo.setStatus(mapHotStatus(entity));
        return vo;
    }

    private String mapHotStatus(Activity entity) {
        int status = resolveActivityStatus(entity);
        if (status == 3) {
            return "ended";
        }
        if (status == 2) {
            return "full";
        }
        return "registering";
    }
}
