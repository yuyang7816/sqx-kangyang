package com.sqx.app.mallcommerce.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.vo.CouponVo;
import com.sqx.app.mallcommerce.service.CouponUserService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "移动端-优惠券", description = "UniApp /app/coupon/*")
@RestController
@RequestMapping("/app/coupon")
public class AppCouponController {

    @Resource
    private CouponUserService couponUserService;

    @Login
    @Operation(summary = "我的券包")
    @GetMapping("mine")
    public Result<AppPageVo<CouponVo>> mine(@RequestAttribute Long userId,
                                             @RequestParam(required = false, defaultValue = "unused") String status,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(couponUserService.mine(userId, status, page, limit));
    }
}
