package com.sqx.app.mallcommerce.controller;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.vo.ProductDetailVo;
import com.sqx.app.mallcommerce.domain.vo.ProductVo;
import com.sqx.app.mallcommerce.service.MallProductService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-商城", description = "UniApp /app/mall/*")
@RestController
@RequestMapping("/app/mall")
public class AppMallController {

    @Resource
    private MallProductService mallProductService;

    @Operation(summary = "商品列表")
    @GetMapping("products")
    public Result<AppPageVo<ProductVo>> products(@RequestParam(required = false) String category,
                                                  @RequestParam(required = false) Long categoryId,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer limit,
                                                  @RequestParam(required = false) String keyword) {
        return Result.success(mallProductService.listProducts(category, categoryId, page, limit, keyword));
    }

    @Operation(summary = "商品详情")
    @GetMapping("product/detail")
    public Result<ProductDetailVo> detail(@RequestParam Long id) {
        return Result.success(mallProductService.productDetail(id));
    }

    @Operation(summary = "商品分类")
    @GetMapping("categories")
    public Result<List<Map<String, Object>>> categories() {
        return Result.success(mallProductService.listCategories());
    }
}
