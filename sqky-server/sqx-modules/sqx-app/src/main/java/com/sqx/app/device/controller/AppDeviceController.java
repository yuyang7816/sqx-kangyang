package com.sqx.app.device.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.device.domain.bo.DeviceBindBo;
import com.sqx.app.device.domain.bo.DeviceReportBo;
import com.sqx.app.device.domain.vo.DeviceAlertVo;
import com.sqx.app.device.domain.vo.DeviceItemVo;
import com.sqx.app.device.service.DeviceService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-智能设备", description = "UniApp /app/device/*")
@RestController
@RequestMapping("/app/device")
public class AppDeviceController {

    @Resource
    private DeviceService deviceService;

    @Login
    @Operation(summary = "已绑定设备列表")
    @GetMapping("list")
    public Result<List<DeviceItemVo>> list(@RequestAttribute Long userId) {
        return Result.success(deviceService.listDevices(userId));
    }

    @Login
    @Operation(summary = "绑定设备")
    @PostMapping("bind")
    public Result<Void> bind(@RequestAttribute Long userId, @RequestBody DeviceBindBo bo) {
        deviceService.bindDevice(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "解绑设备")
    @PostMapping("unbind")
    public Result<Void> unbind(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        Object deviceId = body.get("deviceId");
        Long id = deviceId instanceof Number ? ((Number) deviceId).longValue() : Long.parseLong(String.valueOf(deviceId));
        deviceService.unbindDevice(userId, id);
        return Result.success();
    }

    @Operation(summary = "IoT 设备数据上报")
    @PostMapping("report")
    public Result<Void> report(@RequestBody DeviceReportBo bo) {
        deviceService.report(bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "预警记录")
    @GetMapping("alerts")
    public Result<AppPageVo<DeviceAlertVo>> alerts(@RequestAttribute Long userId,
                                                   @RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(deviceService.alertList(userId, page, limit));
    }
}
