package com.sqx.app.mallcommerce.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mallcommerce.domain.bo.admin.*;
import com.sqx.app.mallcommerce.domain.vo.admin.*;
import com.sqx.app.mallcommerce.service.MallAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-商城商品", description = "管理端 /admin/mall/*")
@RestController
@RequestMapping("/admin/mall")
public class AdminMallController {

    @Resource
    private MallAdminService mallAdminService;

    @Operation(summary = "商品分页")
    @PostMapping("product/page")
    public Result<IPage<AdminProductVo>> productPage(@RequestBody @Validated ProductPageBo bo) {
        return Result.success(mallAdminService.productPage(bo));
    }

    @Operation(summary = "商品详情")
    @PostMapping("product/info")
    public Result<AdminProductVo> productInfo(@RequestBody @Validated ProductInfoBo bo) {
        return Result.success(mallAdminService.productInfo(bo));
    }

    @Operation(summary = "新增商品")
    @PostMapping("product/save")
    public Result<Void> saveProduct(@RequestBody @Validated ProductSaveBo bo) {
        mallAdminService.saveProduct(bo);
        return Result.success();
    }

    @Operation(summary = "更新商品")
    @PostMapping("product/update")
    public Result<Void> updateProduct(@RequestBody @Validated ProductUpdateBo bo) {
        mallAdminService.updateProduct(bo);
        return Result.success();
    }

    @Operation(summary = "删除商品")
    @PostMapping("product/delete")
    public Result<Void> deleteProduct(@RequestBody @Validated ProductInfoBo bo) {
        mallAdminService.deleteProduct(bo);
        return Result.success();
    }

    @Operation(summary = "分类分页")
    @PostMapping("category/page")
    public Result<IPage<AdminProductCategoryVo>> categoryPage(@RequestBody @Validated ProductCategoryPageBo bo) {
        return Result.success(mallAdminService.categoryPage(bo));
    }

    @Operation(summary = "分类详情")
    @PostMapping("category/info")
    public Result<AdminProductCategoryVo> categoryInfo(@RequestBody @Validated ProductCategoryInfoBo bo) {
        return Result.success(mallAdminService.categoryInfo(bo));
    }

    @Operation(summary = "新增分类")
    @PostMapping("category/save")
    public Result<Void> saveCategory(@RequestBody @Validated ProductCategorySaveBo bo) {
        mallAdminService.saveCategory(bo);
        return Result.success();
    }

    @Operation(summary = "更新分类")
    @PostMapping("category/update")
    public Result<Void> updateCategory(@RequestBody @Validated ProductCategoryUpdateBo bo) {
        mallAdminService.updateCategory(bo);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @PostMapping("category/delete")
    public Result<Void> deleteCategory(@RequestBody @Validated ProductCategoryInfoBo bo) {
        mallAdminService.deleteCategory(bo);
        return Result.success();
    }

    @Operation(summary = "SKU分页")
    @PostMapping("sku/page")
    public Result<IPage<AdminProductSkuVo>> skuPage(@RequestBody @Validated ProductSkuPageBo bo) {
        return Result.success(mallAdminService.skuPage(bo));
    }

    @Operation(summary = "SKU详情")
    @PostMapping("sku/info")
    public Result<AdminProductSkuVo> skuInfo(@RequestBody @Validated ProductSkuInfoBo bo) {
        return Result.success(mallAdminService.skuInfo(bo));
    }

    @Operation(summary = "新增SKU")
    @PostMapping("sku/save")
    public Result<Void> saveSku(@RequestBody @Validated ProductSkuSaveBo bo) {
        mallAdminService.saveSku(bo);
        return Result.success();
    }

    @Operation(summary = "更新SKU")
    @PostMapping("sku/update")
    public Result<Void> updateSku(@RequestBody @Validated ProductSkuUpdateBo bo) {
        mallAdminService.updateSku(bo);
        return Result.success();
    }

    @Operation(summary = "删除SKU")
    @PostMapping("sku/delete")
    public Result<Void> deleteSku(@RequestBody @Validated ProductSkuInfoBo bo) {
        mallAdminService.deleteSku(bo);
        return Result.success();
    }
}
