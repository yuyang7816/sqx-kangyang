package com.sqx.app.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.activity.domain.bo.*;
import com.sqx.app.activity.domain.vo.ActivityRegistrationVo;
import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.activity.service.ActivityService;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-社区活动", description = "管理端-社区活动 CRUD 与报名名单")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/activity")
public class AdminActivityController {

    @Resource
    private ActivityService activityService;

    @Operation(summary = "新增活动")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated ActivitySaveBo bo) {
        activityService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "活动分页列表")
    @PostMapping("page")
    public Result<IPage<ActivityVo>> page(@RequestBody @Validated ActivityPageBo bo) {
        return Result.success(activityService.pageInfo(bo));
    }

    @Operation(summary = "活动详情")
    @PostMapping("info")
    public Result<ActivityVo> info(@RequestBody @Validated ActivityInfoBo bo) {
        return Result.success(activityService.info(bo));
    }

    @Operation(summary = "更新活动")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated ActivityUpdateBo bo) {
        activityService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除活动")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated ActivityInfoBo bo) {
        activityService.delete(bo);
        return Result.success();
    }

    @Operation(summary = "结束活动")
    @PostMapping("end")
    public Result<Void> end(@RequestBody @Validated ActivityInfoBo bo) {
        activityService.endActivity(bo);
        return Result.success();
    }

    @Operation(summary = "报名名单分页")
    @PostMapping("registrations")
    public Result<IPage<ActivityRegistrationVo>> registrations(@RequestBody @Validated ActivityRegistrationPageBo bo) {
        return Result.success(activityService.registrationPage(bo));
    }
}
