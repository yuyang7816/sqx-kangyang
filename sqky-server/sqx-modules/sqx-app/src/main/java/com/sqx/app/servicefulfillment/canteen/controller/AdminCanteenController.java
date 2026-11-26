package com.sqx.app.servicefulfillment.canteen.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.servicefulfillment.canteen.domain.bo.*;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDailyMenuVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenDishVo;
import com.sqx.app.servicefulfillment.canteen.domain.vo.CanteenOrderVo;
import com.sqx.app.servicefulfillment.canteen.service.CanteenService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-食堂订餐", description = "管理端 /admin/canteen/*")
@RestController
@RequestMapping("/admin/canteen")
public class AdminCanteenController {

    @Resource
    private CanteenService canteenService;

    @Operation(summary = "新增菜品")
    @PostMapping("dish/save")
    public Result<Void> saveDish(@RequestBody @Validated CanteenDishSaveBo bo) {
        canteenService.saveDish(bo);
        return Result.success();
    }

    @Operation(summary = "更新菜品")
    @PostMapping("dish/update")
    public Result<Void> updateDish(@RequestBody @Validated CanteenDishUpdateBo bo) {
        canteenService.updateDish(bo);
        return Result.success();
    }

    @Operation(summary = "菜品分页")
    @PostMapping("dish/page")
    public Result<IPage<CanteenDishVo>> dishPage(@RequestBody @Validated CanteenDishPageBo bo) {
        return Result.success(canteenService.adminDishPage(bo));
    }

    @Operation(summary = "菜品详情")
    @PostMapping("dish/info")
    public Result<CanteenDishVo> dishInfo(@RequestBody @Validated CanteenDishInfoBo bo) {
        return Result.success(canteenService.adminDishInfo(bo));
    }

    @Operation(summary = "删除菜品（下架）")
    @PostMapping("dish/delete")
    public Result<Void> deleteDish(@RequestBody @Validated CanteenDishInfoBo bo) {
        canteenService.deleteDish(bo);
        return Result.success();
    }

    @Operation(summary = "餐饮订单分页")
    @PostMapping("order/page")
    public Result<IPage<CanteenOrderVo>> orderPage(@RequestBody @Validated CanteenOrderPageBo bo) {
        return Result.success(canteenService.adminOrderPage(bo));
    }

    @Operation(summary = "备餐核销（取餐）")
    @PostMapping("verify")
    public Result<Void> verify(@RequestBody @Validated CanteenVerifyBo bo) {
        canteenService.verify(bo);
        return Result.success();
    }

    @Operation(summary = "确认送达（送餐）")
    @PostMapping("deliver")
    public Result<Void> deliver(@RequestBody @Validated CanteenDeliverBo bo) {
        canteenService.confirmDelivered(bo);
        return Result.success();
    }

    @Operation(summary = "新增每日排菜")
    @PostMapping("daily/save")
    public Result<Void> saveDailyMenu(@RequestBody @Validated CanteenDailyMenuSaveBo bo) {
        canteenService.saveDailyMenu(bo);
        return Result.success();
    }

    @Operation(summary = "更新每日排菜")
    @PostMapping("daily/update")
    public Result<Void> updateDailyMenu(@RequestBody @Validated CanteenDailyMenuUpdateBo bo) {
        canteenService.updateDailyMenu(bo);
        return Result.success();
    }

    @Operation(summary = "删除每日排菜")
    @PostMapping("daily/delete")
    public Result<Void> deleteDailyMenu(@RequestBody @Validated CanteenDailyMenuInfoBo bo) {
        canteenService.deleteDailyMenu(bo);
        return Result.success();
    }

    @Operation(summary = "每日排菜分页")
    @PostMapping("daily/page")
    public Result<IPage<CanteenDailyMenuVo>> dailyMenuPage(@RequestBody @Validated CanteenDailyMenuPageBo bo) {
        return Result.success(canteenService.adminDailyMenuPage(bo));
    }
}
