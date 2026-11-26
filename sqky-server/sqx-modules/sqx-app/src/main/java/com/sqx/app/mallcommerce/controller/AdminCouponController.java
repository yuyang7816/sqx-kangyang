package com.sqx.app.mallcommerce.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mallcommerce.domain.bo.admin.*;
import com.sqx.app.mallcommerce.domain.vo.admin.AdminCouponVo;
import com.sqx.app.mallcommerce.domain.vo.admin.AdminUserCouponVo;
import com.sqx.app.mallcommerce.service.MallAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-优惠券", description = "管理端 /admin/coupon/*")
@RestController
@RequestMapping("/admin/coupon")
public class AdminCouponController {

    @Resource
    private MallAdminService mallAdminService;

    @Operation(summary = "优惠券分页")
    @PostMapping("page")
    public Result<IPage<AdminCouponVo>> page(@RequestBody @Validated CouponPageBo bo) {
        return Result.success(mallAdminService.couponPage(bo));
    }

    @Operation(summary = "优惠券详情")
    @PostMapping("info")
    public Result<AdminCouponVo> info(@RequestBody @Validated CouponInfoBo bo) {
        return Result.success(mallAdminService.couponInfo(bo));
    }

    @Operation(summary = "新增优惠券")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated CouponSaveBo bo) {
        mallAdminService.saveCoupon(bo);
        return Result.success();
    }

    @Operation(summary = "更新优惠券")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated CouponUpdateBo bo) {
        mallAdminService.updateCoupon(bo);
        return Result.success();
    }

    @Operation(summary = "删除优惠券")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated CouponInfoBo bo) {
        mallAdminService.deleteCoupon(bo);
        return Result.success();
    }

    @Operation(summary = "向用户发放优惠券")
    @PostMapping("grant")
    public Result<Void> grant(@RequestBody @Validated CouponGrantBo bo) {
        mallAdminService.grantCoupon(bo);
        return Result.success();
    }

    @Operation(summary = "用户券使用记录分页")
    @PostMapping("user/page")
    public Result<IPage<AdminUserCouponVo>> userPage(@RequestBody @Validated UserCouponPageBo bo) {
        return Result.success(mallAdminService.userCouponPage(bo));
    }
}
