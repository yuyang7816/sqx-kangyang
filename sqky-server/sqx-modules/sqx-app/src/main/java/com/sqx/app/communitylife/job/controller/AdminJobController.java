package com.sqx.app.communitylife.job.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.job.domain.bo.*;
import com.sqx.app.communitylife.job.domain.vo.JobApplicationVo;
import com.sqx.app.communitylife.job.domain.vo.JobPostingVo;
import com.sqx.app.communitylife.job.service.JobService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-岗位管理", description = "管理端 /admin/job/*")
@RestController
@RequestMapping("/admin/job")
public class AdminJobController {

    @Resource
    private JobService jobService;

    @Operation(summary = "新增岗位")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated JobPostingSaveBo bo) {
        jobService.saveJob(bo);
        return Result.success();
    }

    @Operation(summary = "更新岗位")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated JobPostingUpdateBo bo) {
        jobService.updateJob(bo);
        return Result.success();
    }

    @Operation(summary = "岗位分页")
    @PostMapping("page")
    public Result<IPage<JobPostingVo>> page(@RequestBody @Validated JobPostingPageBo bo) {
        return Result.success(jobService.adminJobPage(bo));
    }

    @Operation(summary = "岗位详情")
    @PostMapping("info")
    public Result<JobPostingVo> info(@RequestBody @Validated JobPostingInfoBo bo) {
        return Result.success(jobService.adminJobInfo(bo));
    }

    @Operation(summary = "删除岗位")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated JobPostingInfoBo bo) {
        jobService.deleteJob(bo);
        return Result.success();
    }

    @Operation(summary = "投递记录分页")
    @PostMapping("application/page")
    public Result<IPage<JobApplicationVo>> applicationPage(@RequestBody @Validated JobApplicationPageBo bo) {
        return Result.success(jobService.adminApplicationPage(bo));
    }
}
