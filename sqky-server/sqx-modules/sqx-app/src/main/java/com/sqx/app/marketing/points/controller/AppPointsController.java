package com.sqx.app.marketing.points.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.marketing.points.domain.vo.PointsExchangeVo;
import com.sqx.app.marketing.points.domain.vo.PointsLogVo;
import com.sqx.app.marketing.points.domain.vo.PointsProductVo;
import com.sqx.app.marketing.points.service.PointsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "移动端-积分", description = "UniApp /app/points/*")
@RestController
@RequestMapping("/app/points")
public class AppPointsController {

    @Resource
    private PointsService pointsService;

    @Operation(summary = "积分商品列表")
    @GetMapping("products")
    public Result<AppPageVo<PointsProductVo>> products(@RequestParam(required = false) String categoryId,
                                                        @RequestParam(defaultValue = "1") Integer page,
                                                        @RequestParam(defaultValue = "10") Integer limit,
                                                        @RequestParam(required = false) Integer pageSize) {
        Integer size = pageSize != null && pageSize > 0 ? pageSize : limit;
        return Result.success(pointsService.appProducts(categoryId, page, size));
    }

    @Operation(summary = "积分商品详情")
    @GetMapping("product/detail")
    public Result<PointsProductVo> productDetail(@RequestParam Long id) {
        return Result.success(pointsService.appProductDetail(id));
    }

    @Login
    @Operation(summary = "积分兑换")
    @PostMapping("exchange")
    public Result<PointsExchangeVo> exchange(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        Long productId = body.get("productId") == null ? null : Long.valueOf(body.get("productId").toString());
        return Result.success(pointsService.exchange(userId, productId));
    }

    @Login
    @Operation(summary = "兑换记录")
    @GetMapping("records")
    public Result<AppPageVo<PointsExchangeVo>> records(@RequestAttribute Long userId,
                                                       @RequestParam(defaultValue = "1") Integer page,
                                                       @RequestParam(defaultValue = "10") Integer limit,
                                                       @RequestParam(required = false) Integer pageSize) {
        Integer size = pageSize != null && pageSize > 0 ? pageSize : limit;
        return Result.success(pointsService.appRecords(userId, page, size));
    }

    @Login
    @Operation(summary = "积分变动明细")
    @GetMapping("ledger")
    public Result<AppPageVo<PointsLogVo>> ledger(@RequestAttribute Long userId,
                                                 @RequestParam(required = false) Integer direction,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(pointsService.appLedger(userId, direction, page, limit));
    }
}
