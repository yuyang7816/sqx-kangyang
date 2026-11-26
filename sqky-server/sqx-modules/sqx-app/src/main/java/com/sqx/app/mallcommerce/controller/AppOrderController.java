package com.sqx.app.mallcommerce.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.bo.CreateOrderBo;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.mallcommerce.domain.vo.LogisticsVo;
import com.sqx.app.mallcommerce.domain.vo.OrderDetailVo;
import com.sqx.app.mallcommerce.domain.vo.OrderListVo;
import com.sqx.app.mallcommerce.service.OrderService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.service.IPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Tag(name = "移动端-订单", description = "UniApp /app/order/*")
@RestController
@RequestMapping("/app/order")
public class AppOrderController {

    @Resource
    private OrderService orderService;
    @Resource
    private IPayService iPayService;

    @Login
    @Operation(summary = "创建订单")
    @PostMapping("create")
    public Result<CreateOrderResultVo> create(@RequestAttribute Long userId, @RequestBody CreateOrderBo bo) {
        return Result.success(orderService.create(userId, bo));
    }

    @Login
    @Operation(summary = "微信支付（payScene: ma/mp/h5/app；兼容 tradeType: JSAPI/H5/APP）")
    @PostMapping("wxpay")
    public Result<Map<String, Object>> wxpay(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        return Result.success(orderService.wxpay(userId, body.get("orderId"), body.get("payScene"), body.get("tradeType")));
    }

    @Login
    @Operation(summary = "支付宝支付（payScene: h5=WAP 表单 / app=APP orderInfo）")
    @PostMapping("alipay")
    public Result<Map<String, Object>> alipay(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        return Result.success(orderService.alipay(userId, body.get("orderId"), body.get("returnUrl"), body.get("payScene")));
    }

    @Login
    @Operation(summary = "零钱支付")
    @PostMapping("walletPay")
    public Result<Void> walletPay(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        orderService.walletPay(userId, body.get("orderId"));
        return Result.success();
    }

    @Login
    @Operation(summary = "本地联调模拟支付成功（仅 dev）")
    @PostMapping("mockPay")
    public Result<Void> mockPay(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        orderService.mockPay(userId, body.get("orderId"));
        return Result.success();
    }

    @Login
    @Operation(summary = "订单列表")
    @GetMapping("list")
    public Result<AppPageVo<OrderListVo>> list(@RequestAttribute Long userId,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(orderService.list(userId, status, page, limit));
    }

    @Login
    @Operation(summary = "订单详情")
    @GetMapping("detail")
    public Result<OrderDetailVo> detail(@RequestAttribute Long userId, @RequestParam String orderId) {
        return Result.success(orderService.detail(userId, orderId));
    }

    @Login
    @Operation(summary = "确认收货")
    @PostMapping("confirm")
    public Result<Void> confirm(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        orderService.confirm(userId, body.get("orderId"));
        return Result.success();
    }

    @Login
    @Operation(summary = "取消订单")
    @PostMapping("cancel")
    public Result<Void> cancel(@RequestAttribute Long userId, @RequestBody Map<String, String> body) {
        orderService.cancel(userId, body.get("orderId"));
        return Result.success();
    }

    @Login
    @Operation(summary = "物流信息")
    @GetMapping("logistics")
    public Result<LogisticsVo> logistics(@RequestAttribute Long userId, @RequestParam String orderId) {
        return Result.success(orderService.logistics(userId, orderId));
    }

    /**
     * 微信支付回调别名（无 @Login，供微信服务器匿名 POST；主路径仍为 /app/base/pay/notify/wx）
     */
    @Operation(hidden = true)
    @PostMapping("payNotify")
    public String payNotify(HttpServletRequest request) {
        try {
            return iPayService.notify(request, PayChannel.WX.getValue());
        } catch (Exception e) {
            return "fail";
        }
    }
}
