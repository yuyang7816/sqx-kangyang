package com.sqx.app.staff.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.activity.domain.bo.*;
import com.sqx.app.activity.domain.vo.ActivityRegistrationVo;
import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.base.auth.auth.annotation.Login;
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
import com.sqx.app.staff.service.StaffService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-员工中心", description = "社区员工管理活动/报修/志愿/招聘/食堂等")
@RestController
@RequestMapping("/app/staff")
public class AppStaffController {

    @Resource
    private StaffService staffService;

    @Login
    @Operation(summary = "员工中心首页")
    @GetMapping("home")
    public Result<StaffHomeVo> home(@RequestAttribute Long userId) {
        return Result.success(staffService.home(userId));
    }

    @Login
    @PostMapping("activity/page")
    public Result<IPage<ActivityVo>> activityPage(@RequestAttribute Long userId,
                                                   @RequestBody(required = false) ActivityPageBo bo) {
        return Result.success(staffService.activityPage(userId, bo));
    }

    @Login
    @PostMapping("activity/save")
    public Result<Void> activitySave(@RequestAttribute Long userId,
                                     @RequestBody @Validated ActivitySaveBo bo) {
        staffService.activitySave(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("activity/update")
    public Result<Void> activityUpdate(@RequestAttribute Long userId,
                                       @RequestBody @Validated ActivityUpdateBo bo) {
        staffService.activityUpdate(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("activity/delete")
    public Result<Void> activityDelete(@RequestAttribute Long userId,
                                       @RequestBody @Validated ActivityInfoBo bo) {
        staffService.activityDelete(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("activity/end")
    public Result<Void> activityEnd(@RequestAttribute Long userId,
                                    @RequestBody @Validated ActivityInfoBo bo) {
        staffService.activityEnd(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("activity/registrations")
    public Result<IPage<ActivityRegistrationVo>> activityRegistrations(
            @RequestAttribute Long userId,
            @RequestBody @Validated ActivityRegistrationPageBo bo) {
        return Result.success(staffService.activityRegistrations(userId, bo));
    }

    @Login
    @PostMapping("repair/page")
    public Result<IPage<RepairOrderVo>> repairPage(@RequestAttribute Long userId,
                                                   @RequestBody(required = false) RepairOrderPageBo bo) {
        return Result.success(staffService.repairPage(userId, bo));
    }

    @Login
    @PostMapping("repair/handle")
    public Result<Void> repairHandle(@RequestAttribute Long userId,
                                     @RequestBody @Validated RepairHandleBo bo) {
        staffService.repairHandle(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("volunteer/page")
    public Result<IPage<VolunteerActivityVo>> volunteerPage(
            @RequestAttribute Long userId,
            @RequestBody(required = false) VolunteerActivityPageBo bo) {
        return Result.success(staffService.volunteerPage(userId, bo));
    }

    @Login
    @PostMapping("volunteer/save")
    public Result<Void> volunteerSave(@RequestAttribute Long userId,
                                      @RequestBody @Validated VolunteerActivitySaveBo bo) {
        staffService.volunteerSave(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("volunteer/update")
    public Result<Void> volunteerUpdate(@RequestAttribute Long userId,
                                        @RequestBody @Validated VolunteerActivityUpdateBo bo) {
        staffService.volunteerUpdate(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("volunteer/delete")
    public Result<Void> volunteerDelete(@RequestAttribute Long userId,
                                        @RequestBody @Validated VolunteerActivityInfoBo bo) {
        staffService.volunteerDelete(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("volunteer/end")
    public Result<Void> volunteerEnd(@RequestAttribute Long userId,
                                     @RequestBody @Validated VolunteerActivityInfoBo bo) {
        staffService.volunteerEnd(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("volunteer/apply/page")
    public Result<IPage<VolunteerApplyVo>> volunteerApplyPage(
            @RequestAttribute Long userId,
            @RequestBody @Validated VolunteerApplyPageBo bo) {
        return Result.success(staffService.volunteerApplyPage(userId, bo));
    }

    @Login
    @PostMapping("volunteer/checkin")
    public Result<String> volunteerCheckin(@RequestAttribute Long userId,
                                           @RequestBody @Validated VolunteerCheckinBo bo) {
        return Result.success(staffService.volunteerCheckin(userId, bo));
    }

    @Login
    @PostMapping("job/page")
    public Result<IPage<JobPostingVo>> jobPage(@RequestAttribute Long userId,
                                               @RequestBody(required = false) JobPostingPageBo bo) {
        return Result.success(staffService.jobPage(userId, bo));
    }

    @Login
    @PostMapping("job/save")
    public Result<Void> jobSave(@RequestAttribute Long userId,
                                @RequestBody @Validated JobPostingSaveBo bo) {
        staffService.jobSave(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("job/update")
    public Result<Void> jobUpdate(@RequestAttribute Long userId,
                                  @RequestBody @Validated JobPostingUpdateBo bo) {
        staffService.jobUpdate(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("job/delete")
    public Result<Void> jobDelete(@RequestAttribute Long userId,
                                  @RequestBody @Validated JobPostingInfoBo bo) {
        staffService.jobDelete(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("job/application/page")
    public Result<IPage<JobApplicationVo>> jobApplicationPage(
            @RequestAttribute Long userId,
            @RequestBody @Validated JobApplicationPageBo bo) {
        return Result.success(staffService.jobApplicationPage(userId, bo));
    }

    @Login
    @PostMapping("canteen/dish/page")
    public Result<IPage<CanteenDishVo>> dishPage(@RequestAttribute Long userId,
                                                 @RequestBody(required = false) CanteenDishPageBo bo) {
        return Result.success(staffService.dishPage(userId, bo));
    }

    @Login
    @PostMapping("canteen/dish/save")
    public Result<Void> dishSave(@RequestAttribute Long userId,
                                 @RequestBody @Validated CanteenDishSaveBo bo) {
        staffService.dishSave(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/dish/update")
    public Result<Void> dishUpdate(@RequestAttribute Long userId,
                                   @RequestBody @Validated CanteenDishUpdateBo bo) {
        staffService.dishUpdate(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/dish/delete")
    public Result<Void> dishDelete(@RequestAttribute Long userId,
                                   @RequestBody @Validated CanteenDishInfoBo bo) {
        staffService.dishDelete(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/daily/page")
    public Result<IPage<CanteenDailyMenuVo>> dailyPage(
            @RequestAttribute Long userId,
            @RequestBody(required = false) CanteenDailyMenuPageBo bo) {
        return Result.success(staffService.dailyMenuPage(userId, bo));
    }

    @Login
    @PostMapping("canteen/daily/save")
    public Result<Void> dailySave(@RequestAttribute Long userId,
                                  @RequestBody @Validated CanteenDailyMenuSaveBo bo) {
        staffService.dailyMenuSave(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/daily/update")
    public Result<Void> dailyUpdate(@RequestAttribute Long userId,
                                    @RequestBody @Validated CanteenDailyMenuUpdateBo bo) {
        staffService.dailyMenuUpdate(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/daily/delete")
    public Result<Void> dailyDelete(@RequestAttribute Long userId,
                                    @RequestBody @Validated CanteenDailyMenuInfoBo bo) {
        staffService.dailyMenuDelete(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/order/page")
    public Result<IPage<CanteenOrderVo>> canteenOrderPage(
            @RequestAttribute Long userId,
            @RequestBody(required = false) CanteenOrderPageBo bo) {
        return Result.success(staffService.canteenOrderPage(userId, bo));
    }

    @Login
    @PostMapping("canteen/verify")
    public Result<Void> canteenVerify(@RequestAttribute Long userId,
                                      @RequestBody @Validated CanteenVerifyBo bo) {
        staffService.canteenVerify(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("canteen/deliver")
    public Result<Void> canteenDeliver(@RequestAttribute Long userId,
                                       @RequestBody @Validated CanteenDeliverBo bo) {
        staffService.canteenDeliver(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("news/page")
    public Result<IPage<NewsArticleVo>> newsPage(@RequestAttribute Long userId,
                                                 @RequestBody(required = false) NewsArticlePageBo bo) {
        return Result.success(staffService.newsPage(userId, bo));
    }

    @Login
    @PostMapping("news/save")
    public Result<Void> newsSave(@RequestAttribute Long userId,
                                 @RequestBody @Validated NewsArticleSaveBo bo) {
        staffService.newsSave(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("news/update")
    public Result<Void> newsUpdate(@RequestAttribute Long userId,
                                   @RequestBody @Validated NewsArticleUpdateBo bo) {
        staffService.newsUpdate(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("news/delete")
    public Result<Void> newsDelete(@RequestAttribute Long userId,
                                   @RequestBody @Validated NewsArticleInfoBo bo) {
        staffService.newsDelete(userId, bo);
        return Result.success();
    }

    @Login
    @GetMapping("news/categories")
    public Result<List<NewsCategoryVo>> newsCategories(@RequestAttribute Long userId) {
        return Result.success(staffService.newsCategories(userId));
    }
}
