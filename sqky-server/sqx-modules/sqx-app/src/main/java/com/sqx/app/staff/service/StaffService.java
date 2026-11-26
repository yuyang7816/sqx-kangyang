package com.sqx.app.staff.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.activity.domain.bo.*;
import com.sqx.app.activity.domain.vo.ActivityRegistrationVo;
import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.communitylife.job.domain.bo.*;
import com.sqx.app.communitylife.job.domain.vo.JobApplicationVo;
import com.sqx.app.communitylife.job.domain.vo.JobPostingVo;
import com.sqx.app.communitylife.repair.domain.bo.RepairHandleBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairOrderPageBo;
import com.sqx.app.communitylife.repair.domain.vo.RepairOrderVo;
import com.sqx.app.communitylife.volunteer.domain.bo.*;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerActivityVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerApplyVo;
import com.sqx.app.news.domain.bo.NewsArticleInfoBo;
import com.sqx.app.news.domain.bo.NewsArticlePageBo;
import com.sqx.app.news.domain.bo.NewsArticleSaveBo;
import com.sqx.app.news.domain.bo.NewsArticleUpdateBo;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.domain.vo.NewsCategoryVo;
import com.sqx.app.servicefulfillment.canteen.domain.bo.*;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDailyMenuVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDishVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenOrderVo;
import com.sqx.app.staff.domain.vo.StaffHomeVo;

import java.util.List;

public interface StaffService {

    StaffHomeVo home(Long userId);

    IPage<ActivityVo> activityPage(Long userId, ActivityPageBo bo);

    void activitySave(Long userId, ActivitySaveBo bo);

    void activityUpdate(Long userId, ActivityUpdateBo bo);

    void activityDelete(Long userId, ActivityInfoBo bo);

    void activityEnd(Long userId, ActivityInfoBo bo);

    IPage<ActivityRegistrationVo> activityRegistrations(Long userId, ActivityRegistrationPageBo bo);

    IPage<RepairOrderVo> repairPage(Long userId, RepairOrderPageBo bo);

    void repairHandle(Long userId, RepairHandleBo bo);

    IPage<VolunteerActivityVo> volunteerPage(Long userId, VolunteerActivityPageBo bo);

    void volunteerSave(Long userId, VolunteerActivitySaveBo bo);

    void volunteerUpdate(Long userId, VolunteerActivityUpdateBo bo);

    void volunteerDelete(Long userId, VolunteerActivityInfoBo bo);

    void volunteerEnd(Long userId, VolunteerActivityInfoBo bo);

    IPage<VolunteerApplyVo> volunteerApplyPage(Long userId, VolunteerApplyPageBo bo);

    String volunteerCheckin(Long userId, VolunteerCheckinBo bo);

    IPage<JobPostingVo> jobPage(Long userId, JobPostingPageBo bo);

    void jobSave(Long userId, JobPostingSaveBo bo);

    void jobUpdate(Long userId, JobPostingUpdateBo bo);

    void jobDelete(Long userId, JobPostingInfoBo bo);

    IPage<JobApplicationVo> jobApplicationPage(Long userId, JobApplicationPageBo bo);

    IPage<CanteenDishVo> dishPage(Long userId, CanteenDishPageBo bo);

    void dishSave(Long userId, CanteenDishSaveBo bo);

    void dishUpdate(Long userId, CanteenDishUpdateBo bo);

    void dishDelete(Long userId, CanteenDishInfoBo bo);

    IPage<CanteenDailyMenuVo> dailyMenuPage(Long userId, CanteenDailyMenuPageBo bo);

    void dailyMenuSave(Long userId, CanteenDailyMenuSaveBo bo);

    void dailyMenuUpdate(Long userId, CanteenDailyMenuUpdateBo bo);

    void dailyMenuDelete(Long userId, CanteenDailyMenuInfoBo bo);

    IPage<CanteenOrderVo> canteenOrderPage(Long userId, CanteenOrderPageBo bo);

    void canteenVerify(Long userId, CanteenVerifyBo bo);

    void canteenDeliver(Long userId, CanteenDeliverBo bo);

    IPage<NewsArticleVo> newsPage(Long userId, NewsArticlePageBo bo);

    void newsSave(Long userId, NewsArticleSaveBo bo);

    void newsUpdate(Long userId, NewsArticleUpdateBo bo);

    void newsDelete(Long userId, NewsArticleInfoBo bo);

    List<NewsCategoryVo> newsCategories(Long userId);
}
