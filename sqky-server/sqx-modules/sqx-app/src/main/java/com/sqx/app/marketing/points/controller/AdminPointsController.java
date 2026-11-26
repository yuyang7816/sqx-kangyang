package com.sqx.app.marketing.points.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.marketing.points.domain.bo.*;
import com.sqx.app.marketing.points.domain.vo.PointsExchangeVo;
import com.sqx.app.marketing.points.domain.vo.PointsLogVo;
import com.sqx.app.marketing.points.domain.vo.PointsProductVo;
import com.sqx.app.marketing.points.service.PointsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-积分商城", description = "管理端 /admin/points/*")
@RestController
@RequestMapping("/admin/points")
public class AdminPointsController {

    @Resource
    private PointsService pointsService;

    @Operation(summary = "新增积分商品")
    @PostMapping("product/save")
    public Result<Void> saveProduct(@RequestBody @Validated PointsProductSaveBo bo) {
        pointsService.saveProduct(bo);
        return Result.success();
    }

    @Operation(summary = "积分商品分页")
    @PostMapping("product/page")
    public Result<IPage<PointsProductVo>> productPage(@RequestBody @Validated PointsProductPageBo bo) {
        return Result.success(pointsService.adminProductPage(bo));
    }

    @Operation(summary = "积分商品详情")
    @PostMapping("product/info")
    public Result<PointsProductVo> productInfo(@RequestBody @Validated PointsProductInfoBo bo) {
        return Result.success(pointsService.adminProductInfo(bo));
    }

    @Operation(summary = "更新积分商品")
    @PostMapping("product/update")
    public Result<Void> updateProduct(@RequestBody @Validated PointsProductUpdateBo bo) {
        pointsService.updateProduct(bo);
        return Result.success();
    }

    @Operation(summary = "删除积分商品")
    @PostMapping("product/delete")
    public Result<Void> deleteProduct(@RequestBody @Validated PointsProductInfoBo bo) {
        pointsService.deleteProduct(bo);
        return Result.success();
    }

    @Operation(summary = "兑换单分页")
    @PostMapping("exchange/page")
    public Result<IPage<PointsExchangeVo>> exchangePage(@RequestBody @Validated PointsExchangePageBo bo) {
        return Result.success(pointsService.adminExchangePage(bo));
    }

    @Operation(summary = "自提核销")
    @PostMapping("exchange/verify")
    public Result<Void> verifyExchange(@RequestBody @Validated PointsExchangeVerifyBo bo) {
        pointsService.verifyExchange(bo);
        return Result.success();
    }

    @Operation(summary = "积分变动明细")
    @PostMapping("log/page")
    public Result<IPage<PointsLogVo>> logPage(@RequestBody @Validated PointsLogPageBo bo) {
        return Result.success(pointsService.adminLedgerPage(bo));
    }

    @Operation(summary = "调整用户积分")
    @PostMapping("adjust")
    public Result<Void> adjust(@RequestBody @Validated PointsAdjustBo bo) {
        pointsService.adminAdjustPoints(bo);
        return Result.success();
    }
}
