package com.sqx.app.health.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.health.domain.bo.*;
import com.sqx.app.health.domain.vo.*;
import com.sqx.app.health.service.HealthService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-健康档案", description = "管理端健康档案/预警/家属绑定")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/health")
public class AdminHealthController {

    @Resource
    private HealthService healthService;

    @Operation(summary = "健康档案分页")
    @PostMapping("profile/page")
    public Result<IPage<HealthProfileVo>> profilePage(@RequestBody @Validated HealthProfilePageBo bo) {
        return Result.success(healthService.adminProfilePage(bo));
    }

    @Operation(summary = "健康档案详情")
    @PostMapping("profile/info")
    public Result<HealthProfileVo> profileInfo(@RequestBody @Validated HealthProfileInfoBo bo) {
        return Result.success(healthService.adminProfileInfo(bo));
    }

    @Operation(summary = "预警规则分页")
    @PostMapping("alertRule/page")
    public Result<IPage<AlertRuleVo>> alertRulePage(@RequestBody @Validated AlertRulePageBo bo) {
        return Result.success(healthService.alertRulePage(bo));
    }

    @Operation(summary = "新增预警规则")
    @PostMapping("alertRule/save")
    public Result<Void> saveAlertRule(@RequestBody @Validated AlertRuleSaveBo bo) {
        healthService.saveAlertRule(bo);
        return Result.success();
    }

    @Operation(summary = "预警规则详情")
    @PostMapping("alertRule/info")
    public Result<AlertRuleVo> alertRuleInfo(@RequestBody @Validated AlertRuleInfoBo bo) {
        return Result.success(healthService.alertRuleInfo(bo));
    }

    @Operation(summary = "更新预警规则")
    @PostMapping("alertRule/update")
    public Result<Void> updateAlertRule(@RequestBody @Validated AlertRuleUpdateBo bo) {
        healthService.updateAlertRule(bo);
        return Result.success();
    }

    @Operation(summary = "删除预警规则")
    @PostMapping("alertRule/delete")
    public Result<Void> deleteAlertRule(@RequestBody @Validated AlertRuleInfoBo bo) {
        healthService.deleteAlertRule(bo);
        return Result.success();
    }

    @Operation(summary = "预警事件分页")
    @PostMapping("alertEvent/page")
    public Result<IPage<AlertEventVo>> alertEventPage(@RequestBody @Validated AlertEventPageBo bo) {
        return Result.success(healthService.alertEventPage(bo));
    }

    @Operation(summary = "健康数据记录分页")
    @PostMapping("record/page")
    public Result<IPage<HealthRecordAdminVo>> recordPage(@RequestBody @Validated HealthRecordPageBo bo) {
        return Result.success(healthService.adminRecordPage(bo));
    }

    @Operation(summary = "家属绑定关系分页")
    @PostMapping("relative/page")
    public Result<IPage<RelativeBindingVo>> relativePage(@RequestBody @Validated RelativeBindingPageBo bo) {
        return Result.success(healthService.relativeBindingPage(bo));
    }
}
