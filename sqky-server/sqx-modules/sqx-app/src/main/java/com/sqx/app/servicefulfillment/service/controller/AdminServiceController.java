package com.sqx.app.servicefulfillment.service.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.servicefulfillment.service.domain.bo.*;
import com.sqx.app.servicefulfillment.service.domain.vo.ServiceBookingVo;
import com.sqx.app.servicefulfillment.service.domain.vo.ServiceItemAdminVo;
import com.sqx.app.servicefulfillment.service.domain.vo.ServiceStaffStatsVo;
import com.sqx.app.servicefulfillment.service.service.ServiceBookingBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-上门服务", description = "管理端 /admin/service/*")
@RestController
@RequestMapping("/admin/service")
public class AdminServiceController {

    @Resource
    private ServiceBookingBizService serviceBookingBizService;

    @Operation(summary = "新增服务项目")
    @PostMapping("item/save")
    public Result<Void> saveItem(@RequestBody @Validated ServiceItemSaveBo bo) {
        serviceBookingBizService.saveItem(bo);
        return Result.success();
    }

    @Operation(summary = "更新服务项目")
    @PostMapping("item/update")
    public Result<Void> updateItem(@RequestBody @Validated ServiceItemUpdateBo bo) {
        serviceBookingBizService.updateItem(bo);
        return Result.success();
    }

    @Operation(summary = "服务项目分页")
    @PostMapping("item/page")
    public Result<IPage<ServiceItemAdminVo>> itemPage(@RequestBody @Validated ServiceItemPageBo bo) {
        return Result.success(serviceBookingBizService.adminItemPage(bo));
    }

    @Operation(summary = "服务项目详情")
    @PostMapping("item/info")
    public Result<ServiceItemAdminVo> itemInfo(@RequestBody @Validated ServiceItemInfoBo bo) {
        return Result.success(serviceBookingBizService.adminItemInfo(bo));
    }

    @Operation(summary = "删除服务项目（下架）")
    @PostMapping("item/delete")
    public Result<Void> deleteItem(@RequestBody @Validated ServiceItemInfoBo bo) {
        serviceBookingBizService.deleteItem(bo);
        return Result.success();
    }

    @Operation(summary = "预约单分页")
    @PostMapping("booking/page")
    public Result<IPage<ServiceBookingVo>> bookingPage(@RequestBody @Validated ServiceBookingPageBo bo) {
        return Result.success(serviceBookingBizService.adminBookingPage(bo));
    }

    @Operation(summary = "服务派单/接单")
    @PostMapping("accept")
    public Result<Void> accept(@RequestBody @Validated ServiceAcceptBo bo) {
        serviceBookingBizService.accept(bo);
        return Result.success();
    }

    @Operation(summary = "服务人员评价均分")
    @PostMapping("staff/stats")
    public Result<List<ServiceStaffStatsVo>> staffStats() {
        return Result.success(serviceBookingBizService.adminStaffStats());
    }
}
