package com.sqx.app.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.device.domain.bo.*;
import com.sqx.app.device.domain.vo.DeviceBindingVo;
import com.sqx.app.device.domain.vo.DeviceModelVo;
import com.sqx.app.device.service.DeviceService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-智能设备", description = "管理端设备型号/绑定管理")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/device")
public class AdminDeviceController {

    @Resource
    private DeviceService deviceService;

    @Operation(summary = "设备型号分页")
    @PostMapping("model/page")
    public Result<IPage<DeviceModelVo>> modelPage(@RequestBody @Validated DeviceModelPageBo bo) {
        return Result.success(deviceService.modelPage(bo));
    }

    @Operation(summary = "新增设备型号")
    @PostMapping("model/save")
    public Result<Void> saveModel(@RequestBody @Validated DeviceModelSaveBo bo) {
        deviceService.saveModel(bo);
        return Result.success();
    }

    @Operation(summary = "设备型号详情")
    @PostMapping("model/info")
    public Result<DeviceModelVo> modelInfo(@RequestBody @Validated DeviceModelInfoBo bo) {
        return Result.success(deviceService.modelInfo(bo));
    }

    @Operation(summary = "更新设备型号")
    @PostMapping("model/update")
    public Result<Void> updateModel(@RequestBody @Validated DeviceModelUpdateBo bo) {
        deviceService.updateModel(bo);
        return Result.success();
    }

    @Operation(summary = "删除设备型号")
    @PostMapping("model/delete")
    public Result<Void> deleteModel(@RequestBody @Validated DeviceModelInfoBo bo) {
        deviceService.deleteModel(bo);
        return Result.success();
    }

    @Operation(summary = "设备绑定分页")
    @PostMapping("binding/page")
    public Result<IPage<DeviceBindingVo>> bindingPage(@RequestBody @Validated DeviceBindingPageBo bo) {
        return Result.success(deviceService.bindingPage(bo));
    }
}
