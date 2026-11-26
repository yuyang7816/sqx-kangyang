package com.sqx.app.health.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.health.domain.bo.HealthProfileSaveBo;
import com.sqx.app.health.domain.bo.HealthRecordAddBo;
import com.sqx.app.health.domain.vo.*;
import com.sqx.app.health.service.HealthService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-健康档案", description = "UniApp /app/health/*")
@RestController
@RequestMapping("/app/health")
public class AppHealthController {

    @Resource
    private HealthService healthService;

    @Login
    @Operation(summary = "获取健康档案")
    @GetMapping("profile")
    public Result<HealthProfileVo> profile(@RequestAttribute Long userId) {
        return Result.success(healthService.getProfile(userId));
    }

    @Login
    @Operation(summary = "保存健康档案")
    @PostMapping("profile/save")
    public Result<Void> saveProfile(@RequestAttribute Long userId,
                                    @RequestBody @Validated HealthProfileSaveBo bo) {
        healthService.saveProfile(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "保存健康档案（兼容路径）")
    @PostMapping("profile")
    public Result<Void> saveProfileAlias(@RequestAttribute Long userId,
                                         @RequestBody @Validated HealthProfileSaveBo bo) {
        healthService.saveProfile(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "家属列表")
    @GetMapping("relative/list")
    public Result<List<RelativeVo>> relativeList(@RequestAttribute Long userId) {
        return Result.success(healthService.listRelatives(userId));
    }

    @Login
    @Operation(summary = "待我确认的家属绑定请求")
    @GetMapping("relative/pending")
    public Result<List<RelativeVo>> relativePending(@RequestAttribute Long userId) {
        return Result.success(healthService.listPendingRelativeRequests(userId));
    }

    @Login
    @Operation(summary = "家属健康详情")
    @GetMapping("relative/detail")
    public Result<RelativeHealthVo> relativeDetail(@RequestAttribute Long userId,
                                                     @RequestParam("userId") Long targetUserId) {
        return Result.success(healthService.relativeDetail(userId, targetUserId));
    }

    @Login
    @Operation(summary = "发起家属绑定")
    @PostMapping("relative/bind")
    public Result<Void> bindRelative(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        healthService.bindRelative(userId, body.get("phone"));
        return Result.success();
    }

    @Login
    @Operation(summary = "确认家属绑定")
    @PostMapping("relative/confirm")
    public Result<Void> confirmRelative(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        healthService.confirmRelative(userId, parseLong(body.get("requestId")), true);
        return Result.success();
    }

    @Login
    @Operation(summary = "拒绝家属绑定")
    @PostMapping("relative/reject")
    public Result<Void> rejectRelative(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        healthService.confirmRelative(userId, parseLong(body.get("requestId")), false);
        return Result.success();
    }

    @Login
    @Operation(summary = "解除家属绑定")
    @PostMapping("relative/unbind")
    public Result<Void> unbindRelative(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        healthService.unbindRelative(userId, parseLong(body.get("userId")));
        return Result.success();
    }

    @Login
    @Operation(summary = "健康数据列表/趋势")
    @GetMapping("data")
    public Result<HealthDataVo> healthData(@RequestAttribute Long userId,
                                           @RequestParam(required = false) String type,
                                           @RequestParam(required = false) String range,
                                           @RequestParam(value = "userId", required = false) Long targetUserId) {
        return Result.success(healthService.healthData(userId, type, range, targetUserId));
    }

    @Login
    @Operation(summary = "健康数据明细")
    @GetMapping("detail")
    public Result<HealthDetailVo> healthDetail(@RequestAttribute Long userId,
                                               @RequestParam String type,
                                               @RequestParam(required = false) String startDate,
                                               @RequestParam(required = false) String endDate) {
        return Result.success(healthService.healthDetail(userId, type, startDate, endDate));
    }

    @Login
    @Operation(summary = "手动录入健康数据")
    @PostMapping("record/add")
    public Result<HealthRecordVo> addRecord(@RequestAttribute Long userId, @RequestBody HealthRecordAddBo bo) {
        return Result.success(healthService.addRecord(userId, bo, "manual", null));
    }

    private Long parseLong(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            return ((Number) val).longValue();
        }
        return Long.parseLong(String.valueOf(val));
    }
}
