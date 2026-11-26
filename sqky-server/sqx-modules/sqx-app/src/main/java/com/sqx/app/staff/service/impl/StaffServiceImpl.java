package com.sqx.app.staff.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.activity.db.service.IActivityService;
import com.sqx.app.activity.domain.bo.*;
import com.sqx.app.activity.domain.entity.Activity;
import com.sqx.app.activity.domain.vo.ActivityRegistrationVo;
import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.activity.service.ActivityService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.communitylife.job.db.service.IJobApplicationService;
import com.sqx.app.communitylife.job.db.service.IJobPostingService;
import com.sqx.app.communitylife.job.domain.bo.*;
import com.sqx.app.communitylife.job.domain.entity.JobApplication;
import com.sqx.app.communitylife.job.domain.entity.JobPosting;
import com.sqx.app.communitylife.job.domain.vo.JobApplicationVo;
import com.sqx.app.communitylife.job.domain.vo.JobPostingVo;
import com.sqx.app.communitylife.job.service.JobService;
import com.sqx.app.communitylife.repair.db.service.IRepairOrderService;
import com.sqx.app.communitylife.repair.domain.bo.RepairHandleBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairOrderPageBo;
import com.sqx.app.communitylife.repair.domain.entity.RepairOrder;
import com.sqx.app.communitylife.repair.domain.vo.RepairOrderVo;
import com.sqx.app.communitylife.repair.service.RepairService;
import com.sqx.app.communitylife.volunteer.db.service.IVolunteerActivityService;
import com.sqx.app.communitylife.volunteer.domain.bo.*;
import com.sqx.app.communitylife.volunteer.domain.entity.VolunteerActivity;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerActivityVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerApplyVo;
import com.sqx.app.communitylife.volunteer.service.VolunteerService;
import com.sqx.app.news.db.service.INewsArticleService;
import com.sqx.app.news.domain.bo.NewsArticleInfoBo;
import com.sqx.app.news.domain.bo.NewsArticlePageBo;
import com.sqx.app.news.domain.bo.NewsArticleSaveBo;
import com.sqx.app.news.domain.bo.NewsArticleUpdateBo;
import com.sqx.app.news.domain.entity.NewsArticle;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.domain.vo.NewsCategoryVo;
import com.sqx.app.news.service.NewsService;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenDailyMenuService;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenOrderService;
import com.sqx.app.servicefulfillment.canteen.domain.bo.*;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenDailyMenu;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenOrder;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDailyMenuVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDishVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenOrderVo;
import com.sqx.app.servicefulfillment.canteen.service.CanteenService;
import com.sqx.app.staff.domain.vo.StaffHomeVo;
import com.sqx.app.staff.domain.vo.StaffModuleVo;
import com.sqx.app.staff.domain.vo.StaffStatsVo;
import com.sqx.app.staff.service.StaffService;
import com.sqx.app.staff.support.StaffContext;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class StaffServiceImpl implements StaffService {

    @Resource
    private IUserService iUserService;
    @Resource
    private ICommunityService iCommunityService;
    @Resource
    private ActivityService activityService;
    @Resource
    private RepairService repairService;
    @Resource
    private VolunteerService volunteerService;
    @Resource
    private JobService jobService;
    @Resource
    private CanteenService canteenService;
    @Resource
    private NewsService newsService;
    @Resource
    private INewsArticleService iNewsArticleService;
    @Resource
    private IRepairOrderService iRepairOrderService;
    @Resource
    private IJobApplicationService iJobApplicationService;
    @Resource
    private IJobPostingService iJobPostingService;
    @Resource
    private IActivityService iActivityService;
    @Resource
    private IVolunteerActivityService iVolunteerActivityService;
    @Resource
    private ICanteenDailyMenuService iCanteenDailyMenuService;
    @Resource
    private ICanteenOrderService iCanteenOrderService;

    private StaffContext requireStaff(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (!Objects.equals(user.getIsServiceStaff(), 1)) {
            throw new BizException("当前账号不是社区员工");
        }
        if (user.getStaffCommunityId() == null) {
            throw new BizException("员工未绑定工作社区，请联系管理员在后台设置");
        }
        return new StaffContext(user, user.getStaffCommunityId());
    }

    @Override
    public StaffHomeVo home(Long userId) {
        StaffContext ctx = requireStaff(userId);
        StaffHomeVo vo = new StaffHomeVo();
        vo.setIsServiceStaff(true);
        vo.setUserName(ctx.getUser().getUserName());
        vo.setPhone(ctx.getUser().getPhone());
        vo.setCommunityId(ctx.getCommunityId());
        Community community = iCommunityService.getById(ctx.getCommunityId());
        vo.setCommunityName(community != null ? community.getCommunityName() : null);
        vo.setAvatar(ctx.getUser().getAvatar());
        StaffStatsVo stats = buildStats(userId, ctx.getCommunityId());
        vo.setStats(stats);
        vo.setModules(defaultModules(stats));
        return vo;
    }

    private StaffStatsVo buildStats(Long userId, Long staffCommunityId) {
        StaffStatsVo stats = new StaffStatsVo();
        try {
            stats.setPendingRepair((int) iRepairOrderService.count(new QueryWrapper<RepairOrder>().lambda()
                    .eq(RepairOrder::getCommunityId, staffCommunityId)
                    .eq(RepairOrder::getStatus, 1)));
            stats.setProcessingRepair((int) iRepairOrderService.count(new QueryWrapper<RepairOrder>().lambda()
                    .eq(RepairOrder::getCommunityId, staffCommunityId)
                    .eq(RepairOrder::getStatus, 2)));
            stats.setServiceTodo(0);
            List<Long> jobIds = iJobPostingService.list(new QueryWrapper<JobPosting>().lambda()
                            .eq(JobPosting::getCommunityId, staffCommunityId)
                            .select(JobPosting::getId))
                    .stream().map(JobPosting::getId).collect(Collectors.toList());
            if (jobIds.isEmpty()) {
                stats.setPendingJobApply(0);
            } else {
                stats.setPendingJobApply((int) iJobApplicationService.count(new QueryWrapper<JobApplication>().lambda()
                        .eq(JobApplication::getStatus, 1)
                        .in(JobApplication::getJobId, jobIds)));
            }
            stats.setOpenActivity((int) iActivityService.count(new QueryWrapper<Activity>().lambda()
                    .eq(Activity::getCommunityId, staffCommunityId)
                    .eq(Activity::getState, 1)
                    .and(w -> w.isNull(Activity::getStatus).or().ne(Activity::getStatus, 3))
                    .and(w -> w.isNull(Activity::getEndTime).or().gt(Activity::getEndTime, LocalDateTime.now()))));
            stats.setOpenVolunteer((int) iVolunteerActivityService.count(new QueryWrapper<VolunteerActivity>().lambda()
                    .eq(VolunteerActivity::getCommunityId, staffCommunityId)
                    .eq(VolunteerActivity::getState, 1)
                    .and(w -> w.isNull(VolunteerActivity::getStatus).or().ne(VolunteerActivity::getStatus, 3))
                    .and(w -> w.isNull(VolunteerActivity::getEndTime).or().gt(VolunteerActivity::getEndTime, LocalDateTime.now()))));
            stats.setPublishedNews((int) iNewsArticleService.count(new QueryWrapper<NewsArticle>().lambda()
                    .eq(NewsArticle::getCommunityId, staffCommunityId)
                    .eq(NewsArticle::getStatus, 1)));
        } catch (Exception e) {
            if (stats.getPendingRepair() == null) stats.setPendingRepair(0);
            if (stats.getProcessingRepair() == null) stats.setProcessingRepair(0);
            if (stats.getServiceTodo() == null) stats.setServiceTodo(0);
            if (stats.getPendingJobApply() == null) stats.setPendingJobApply(0);
            if (stats.getOpenActivity() == null) stats.setOpenActivity(0);
            if (stats.getOpenVolunteer() == null) stats.setOpenVolunteer(0);
            if (stats.getPublishedNews() == null) stats.setPublishedNews(0);
        }
        return stats;
    }

    private List<StaffModuleVo> defaultModules(StaffStatsVo stats) {
        int repairBadge = safe(stats.getPendingRepair()) + safe(stats.getProcessingRepair());
        return Arrays.asList(
                new StaffModuleVo("repair", "service", "报修工单", "处理居民报修申请",
                        "setting", repairBadge, "/pages/staff/repair"),
                new StaffModuleVo("activity", "ops", "社区活动", "发布与管理活动、查看报名",
                        "calendar", safe(stats.getOpenActivity()), "/pages/staff/activity"),
                new StaffModuleVo("volunteer", "ops", "志愿服务", "发布志愿活动、核销签到",
                        "heart", safe(stats.getOpenVolunteer()), "/pages/staff/volunteer"),
                new StaffModuleVo("news", "ops", "资讯与公告", "发布健康资讯与社区公告",
                        "file-text", safe(stats.getPublishedNews()), "/pages/staff/news"),
                new StaffModuleVo("job", "life", "就业招聘", "发布岗位、联系求职者",
                        "account", safe(stats.getPendingJobApply()), "/pages/staff/job"),
                new StaffModuleVo("canteen", "life", "食堂排菜", "菜品、每日菜单与取餐核销",
                        "bag", 0, "/pages/staff/canteen")
        );
    }

    private int safe(Integer n) {
        return n == null ? 0 : Math.max(n, 0);
    }

    @Override
    public IPage<ActivityVo> activityPage(Long userId, ActivityPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new ActivityPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return activityService.pageInfo(bo);
    }

    @Override
    public void activitySave(Long userId, ActivitySaveBo bo) {
        StaffContext ctx = requireStaff(userId);
        bo.setCommunityId(ctx.getCommunityId());
        bo.setPublisherUserId(userId);
        if (StringUtils.isBlank(bo.getActivityCode())) {
            bo.setActivityCode("A" + GenUtil.genOrderNo());
        }
        if (StringUtils.isBlank(bo.getOrganizer())) {
            bo.setOrganizer(ctx.getUser().getUserName());
        }
        activityService.saveInfo(bo);
    }

    @Override
    public void activityUpdate(Long userId, ActivityUpdateBo bo) {
        StaffContext ctx = requireStaff(userId);
        ActivityVo info = activityService.info(toActivityInfo(bo.getId()));
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        bo.setCommunityId(ctx.getCommunityId());
        activityService.updateInfo(bo);
    }

    @Override
    public void activityDelete(Long userId, ActivityInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        ActivityVo info = activityService.info(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        activityService.delete(bo);
    }

    @Override
    public void activityEnd(Long userId, ActivityInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        ActivityVo info = activityService.info(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        activityService.endActivity(bo);
    }

    @Override
    public IPage<ActivityRegistrationVo> activityRegistrations(Long userId, ActivityRegistrationPageBo bo) {
        requireStaff(userId);
        return activityService.registrationPage(bo);
    }

    @Override
    public IPage<RepairOrderVo> repairPage(Long userId, RepairOrderPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new RepairOrderPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return repairService.adminPage(bo);
    }

    @Override
    public void repairHandle(Long userId, RepairHandleBo bo) {
        StaffContext ctx = requireStaff(userId);
        RepairOrder order = iRepairOrderService.getOne(new QueryWrapper<RepairOrder>().lambda()
                .eq(RepairOrder::getOrderNo, bo.getOrderNo())
                .last("LIMIT 1"));
        if (order == null) {
            throw new BizException(AppError.REPAIR_ORDER_NOT_FOUND);
        }
        assertSameCommunity(order.getCommunityId(), ctx.getCommunityId());
        if (StringUtils.isBlank(bo.getHandlerName())) {
            bo.setHandlerName(ctx.getUser().getUserName());
        }
        repairService.handle(bo);
    }

    @Override
    public IPage<VolunteerActivityVo> volunteerPage(Long userId, VolunteerActivityPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new VolunteerActivityPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return volunteerService.adminActivityPage(bo);
    }

    @Override
    public void volunteerSave(Long userId, VolunteerActivitySaveBo bo) {
        StaffContext ctx = requireStaff(userId);
        bo.setCommunityId(ctx.getCommunityId());
        bo.setPublisherUserId(userId);
        if (StringUtils.isBlank(bo.getOrganizer())) {
            bo.setOrganizer(ctx.getUser().getUserName());
        }
        volunteerService.saveActivity(bo);
    }

    @Override
    public void volunteerUpdate(Long userId, VolunteerActivityUpdateBo bo) {
        StaffContext ctx = requireStaff(userId);
        VolunteerActivityVo info = volunteerService.adminActivityInfo(toVolunteerInfo(bo.getId()));
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        bo.setCommunityId(ctx.getCommunityId());
        volunteerService.updateActivity(bo);
    }

    @Override
    public void volunteerDelete(Long userId, VolunteerActivityInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        VolunteerActivityVo info = volunteerService.adminActivityInfo(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        volunteerService.deleteActivity(bo);
    }

    @Override
    public void volunteerEnd(Long userId, VolunteerActivityInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        VolunteerActivityVo info = volunteerService.adminActivityInfo(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        volunteerService.endActivity(bo);
    }

    @Override
    public IPage<VolunteerApplyVo> volunteerApplyPage(Long userId, VolunteerApplyPageBo bo) {
        requireStaff(userId);
        return volunteerService.adminApplyPage(bo);
    }

    @Override
    public String volunteerCheckin(Long userId, VolunteerCheckinBo bo) {
        requireStaff(userId);
        return volunteerService.checkin(bo);
    }

    @Override
    public IPage<JobPostingVo> jobPage(Long userId, JobPostingPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new JobPostingPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return jobService.adminJobPage(bo);
    }

    @Override
    public void jobSave(Long userId, JobPostingSaveBo bo) {
        StaffContext ctx = requireStaff(userId);
        bo.setCommunityId(ctx.getCommunityId());
        bo.setPublisherUserId(userId);
        if (StringUtils.isBlank(bo.getContactPhone())) {
            bo.setContactPhone(ctx.getUser().getPhone());
        }
        if (StringUtils.isBlank(bo.getCompanyName())) {
            Community c = iCommunityService.getById(ctx.getCommunityId());
            bo.setCompanyName(c != null ? c.getCommunityName() : "社区就业");
        }
        jobService.saveJob(bo);
    }

    @Override
    public void jobUpdate(Long userId, JobPostingUpdateBo bo) {
        StaffContext ctx = requireStaff(userId);
        JobPostingVo info = jobService.adminJobInfo(toJobInfo(bo.getId()));
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        bo.setCommunityId(ctx.getCommunityId());
        jobService.updateJob(bo);
    }

    @Override
    public void jobDelete(Long userId, JobPostingInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        JobPostingVo info = jobService.adminJobInfo(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        jobService.deleteJob(bo);
    }

    @Override
    public IPage<JobApplicationVo> jobApplicationPage(Long userId, JobApplicationPageBo bo) {
        requireStaff(userId);
        return jobService.adminApplicationPage(bo);
    }

    @Override
    public IPage<CanteenDishVo> dishPage(Long userId, CanteenDishPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new CanteenDishPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return canteenService.adminDishPage(bo);
    }

    @Override
    public void dishSave(Long userId, CanteenDishSaveBo bo) {
        StaffContext ctx = requireStaff(userId);
        bo.setCommunityId(ctx.getCommunityId());
        canteenService.saveDish(bo);
    }

    @Override
    public void dishUpdate(Long userId, CanteenDishUpdateBo bo) {
        StaffContext ctx = requireStaff(userId);
        CanteenDishVo info = canteenService.adminDishInfo(toDishInfo(bo.getId()));
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        bo.setCommunityId(ctx.getCommunityId());
        canteenService.updateDish(bo);
    }

    @Override
    public void dishDelete(Long userId, CanteenDishInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        CanteenDishVo info = canteenService.adminDishInfo(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        canteenService.deleteDish(bo);
    }

    @Override
    public IPage<CanteenDailyMenuVo> dailyMenuPage(Long userId, CanteenDailyMenuPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new CanteenDailyMenuPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return canteenService.adminDailyMenuPage(bo);
    }

    @Override
    public void dailyMenuSave(Long userId, CanteenDailyMenuSaveBo bo) {
        StaffContext ctx = requireStaff(userId);
        bo.setCommunityId(ctx.getCommunityId());
        canteenService.saveDailyMenu(bo);
    }

    @Override
    public void dailyMenuUpdate(Long userId, CanteenDailyMenuUpdateBo bo) {
        StaffContext ctx = requireStaff(userId);
        CanteenDailyMenu existing = iCanteenDailyMenuService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        assertSameCommunity(existing.getCommunityId(), ctx.getCommunityId());
        canteenService.updateDailyMenu(bo);
    }

    @Override
    public void dailyMenuDelete(Long userId, CanteenDailyMenuInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        CanteenDailyMenu existing = iCanteenDailyMenuService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        assertSameCommunity(existing.getCommunityId(), ctx.getCommunityId());
        canteenService.deleteDailyMenu(bo);
    }

    @Override
    public IPage<CanteenOrderVo> canteenOrderPage(Long userId, CanteenOrderPageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new CanteenOrderPageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        // 核销台只展示已支付订单，未付款不出现在待核销列表
        if (bo.getPaidOnly() == null) {
            bo.setPaidOnly(true);
        }
        return canteenService.adminOrderPage(bo);
    }

    @Override
    public void canteenVerify(Long userId, CanteenVerifyBo bo) {
        StaffContext ctx = requireStaff(userId);
        CanteenOrder order = null;
        if (StringUtils.isNotBlank(bo.getOrderNo())) {
            order = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                    .eq(CanteenOrder::getOrderNo, bo.getOrderNo())
                    .last("LIMIT 1"));
        } else if (StringUtils.isNotBlank(bo.getVoucherCode())) {
            order = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                    .eq(CanteenOrder::getVoucherCode, bo.getVoucherCode())
                    .last("LIMIT 1"));
        }
        if (order != null) {
            assertSameCommunity(order.getCommunityId(), ctx.getCommunityId());
        }
        canteenService.verify(bo);
    }

    @Override
    public void canteenDeliver(Long userId, CanteenDeliverBo bo) {
        StaffContext ctx = requireStaff(userId);
        CanteenOrder order = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, bo.getOrderNo())
                .last("LIMIT 1"));
        if (order != null) {
            assertSameCommunity(order.getCommunityId(), ctx.getCommunityId());
        }
        canteenService.confirmDelivered(bo);
    }

    @Override
    public IPage<NewsArticleVo> newsPage(Long userId, NewsArticlePageBo bo) {
        StaffContext ctx = requireStaff(userId);
        if (bo == null) {
            bo = new NewsArticlePageBo();
        }
        bo.setCommunityId(ctx.getCommunityId());
        return newsService.pageArticle(bo);
    }

    @Override
    public void newsSave(Long userId, NewsArticleSaveBo bo) {
        StaffContext ctx = requireStaff(userId);
        bo.setCommunityId(ctx.getCommunityId());
        bo.setPublisherUserId(userId);
        if (StringUtils.isBlank(bo.getArticleCode())) {
            bo.setArticleCode("N" + GenUtil.genOrderNo());
        }
        newsService.saveArticle(bo);
    }

    @Override
    public void newsUpdate(Long userId, NewsArticleUpdateBo bo) {
        StaffContext ctx = requireStaff(userId);
        NewsArticleVo info = newsService.articleInfo(toNewsInfo(bo.getId()));
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        bo.setCommunityId(ctx.getCommunityId());
        newsService.updateArticle(bo);
    }

    @Override
    public void newsDelete(Long userId, NewsArticleInfoBo bo) {
        StaffContext ctx = requireStaff(userId);
        NewsArticleVo info = newsService.articleInfo(bo);
        assertSameCommunity(info.getCommunityId(), ctx.getCommunityId());
        newsService.deleteArticle(bo);
    }

    @Override
    public List<NewsCategoryVo> newsCategories(Long userId) {
        requireStaff(userId);
        return newsService.staffCategories();
    }

    private void assertSameCommunity(Long entityCommunityId, Long staffCommunityId) {
        if (entityCommunityId == null || !Objects.equals(entityCommunityId, staffCommunityId)) {
            throw new BizException("只能操作本社区数据");
        }
    }

    private ActivityInfoBo toActivityInfo(Long id) {
        ActivityInfoBo bo = new ActivityInfoBo();
        bo.setId(id);
        return bo;
    }

    private VolunteerActivityInfoBo toVolunteerInfo(Long id) {
        VolunteerActivityInfoBo bo = new VolunteerActivityInfoBo();
        bo.setId(id);
        return bo;
    }

    private JobPostingInfoBo toJobInfo(Long id) {
        JobPostingInfoBo bo = new JobPostingInfoBo();
        bo.setId(id);
        return bo;
    }

    private CanteenDishInfoBo toDishInfo(Long id) {
        CanteenDishInfoBo bo = new CanteenDishInfoBo();
        bo.setId(id);
        return bo;
    }

    private NewsArticleInfoBo toNewsInfo(Long id) {
        NewsArticleInfoBo bo = new NewsArticleInfoBo();
        bo.setId(id);
        return bo;
    }
}
