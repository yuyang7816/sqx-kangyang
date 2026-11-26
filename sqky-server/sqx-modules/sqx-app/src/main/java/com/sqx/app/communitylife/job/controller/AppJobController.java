package com.sqx.app.communitylife.job.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitylife.job.domain.bo.JobApplyBo;
import com.sqx.app.communitylife.job.domain.vo.JobApplicationVo;
import com.sqx.app.communitylife.job.domain.vo.JobPostingVo;
import com.sqx.app.communitylife.job.service.JobService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-灵活就业", description = "UniApp /app/job/*")
@RestController
@RequestMapping("/app/job")
public class AppJobController {

    @Resource
    private JobService jobService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "岗位列表")
    @GetMapping("list")
    public Result<AppPageVo<JobPostingVo>> list(@RequestParam(required = false) String category,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer limit,
                                                  @RequestParam(required = false) Long communityId,
                                                  @RequestAttribute(required = false) Long userId) {
        return Result.success(jobService.appList(category, keyword, page, limit, userId, resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "岗位详情")
    @GetMapping("detail")
    public Result<JobPostingVo> detail(@RequestParam String jobCode,
                                        @RequestAttribute(required = false) Long userId) {
        return Result.success(jobService.appDetail(jobCode, userId));
    }

    @Login
    @Operation(summary = "投递岗位")
    @PostMapping("apply")
    public Result<Void> apply(@RequestAttribute Long userId,
                                 @RequestBody @Validated JobApplyBo bo) {
        jobService.apply(bo, userId);
        return Result.success();
    }

    @Login
    @Operation(summary = "我的投递")
    @GetMapping("myApplications")
    public Result<AppPageVo<JobApplicationVo>> myApplications(@RequestAttribute Long userId,
                                                               @RequestParam(defaultValue = "1") Integer page,
                                                               @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(jobService.myApplications(userId, page, limit));
    }

    @Operation(summary = "岗位分类（平台字典「岗位分类」）")
    @GetMapping("categories")
    public Result<List<DictItemVo>> categories() {
        return Result.success(jobService.categories());
    }

    private Long resolveCommunityId(Long communityId, Long userId) {
        if (communityId != null) {
            return communityId;
        }
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }
}
