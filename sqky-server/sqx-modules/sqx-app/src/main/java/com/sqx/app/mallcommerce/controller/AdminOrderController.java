package com.sqx.app.mallcommerce.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mallcommerce.domain.bo.OrderShipBo;
import com.sqx.app.mallcommerce.domain.bo.admin.MallOrderInfoBo;
import com.sqx.app.mallcommerce.domain.bo.admin.MallOrderPageBo;
import com.sqx.app.mallcommerce.domain.vo.OrderDetailVo;
import com.sqx.app.mallcommerce.domain.vo.admin.AdminOrderListVo;
import com.sqx.app.mallcommerce.domain.vo.admin.UserPaymentItemVo;
import com.sqx.app.mallcommerce.service.MallAdminService;
import com.sqx.app.mallcommerce.service.OrderService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "管理端-商城订单", description = "管理端 /admin/order/*")
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Resource
    private OrderService orderService;
    @Resource
    private MallAdminService mallAdminService;

    @Operation(summary = "订单分页")
    @PostMapping("page")
    public Result<IPage<AdminOrderListVo>> page(@RequestBody @Validated MallOrderPageBo bo) {
        return Result.success(mallAdminService.orderPage(bo));
    }

    @Operation(summary = "订单详情")
    @PostMapping("info")
    public Result<OrderDetailVo> info(@RequestBody @Validated MallOrderInfoBo bo) {
        return Result.success(mallAdminService.orderInfo(bo));
    }

    @Operation(summary = "订单发货")
    @PostMapping("ship")
    public Result<Void> ship(@RequestBody OrderShipBo bo) {
        orderService.ship(bo);
        return Result.success();
    }

    @Operation(summary = "用户支付明细（支付成功/退款）")
    @PostMapping("payment/page")
    public Result<IPage<UserPaymentItemVo>> paymentPage(@RequestBody Map<String, Object> body) {
        Long userId = body.get("userId") == null ? null : Long.valueOf(String.valueOf(body.get("userId")));
        Long page = body.get("page") == null ? 1L : Long.valueOf(String.valueOf(body.get("page")));
        Long limit = body.get("limit") == null ? 10L : Long.valueOf(String.valueOf(body.get("limit")));
        return Result.success(mallAdminService.userPaymentPage(userId, page, limit));
    }
}
