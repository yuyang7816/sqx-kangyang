package com.sqx.app.mallcommerce.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.mallcommerce.domain.vo.CartItemVo;
import com.sqx.app.mallcommerce.domain.vo.CouponVo;
import com.sqx.app.mallcommerce.service.CartService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-购物车", description = "UniApp /app/cart/*")
@RestController
@RequestMapping("/app/cart")
public class AppCartController {

    @Resource
    private CartService cartService;

    @Login
    @Operation(summary = "加入购物车")
    @PostMapping("add")
    public Result<Void> add(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        Long productId = toLong(body.get("productId"));
        Long skuId = toLong(body.get("skuId"));
        Integer qty = toInt(body.get("qty"));
        cartService.add(userId, productId, skuId, qty);
        return Result.success();
    }

    @Login
    @Operation(summary = "购物车列表")
    @GetMapping("list")
    public Result<List<CartItemVo>> list(@RequestAttribute Long userId) {
        return Result.success(cartService.list(userId));
    }

    @Login
    @Operation(summary = "更新购物车数量")
    @PostMapping("update")
    public Result<Void> update(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        Long id = toLong(body.get("id"));
        Integer quantity = toInt(body.get("quantity"));
        cartService.update(userId, id, quantity);
        return Result.success();
    }

    @Login
    @Operation(summary = "删除购物车项")
    @PostMapping("delete")
    public Result<Void> delete(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) body.get("ids");
        List<Long> ids = rawIds == null ? java.util.Collections.emptyList()
                : rawIds.stream().map(this::toLong).collect(java.util.stream.Collectors.toList());
        cartService.delete(userId, ids);
        return Result.success();
    }

    @Login
    @Operation(summary = "可用优惠券")
    @GetMapping("coupons")
    public Result<List<CouponVo>> coupons(@RequestAttribute Long userId) {
        return Result.success(cartService.listCoupons(userId));
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }

    private Integer toInt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }
}
