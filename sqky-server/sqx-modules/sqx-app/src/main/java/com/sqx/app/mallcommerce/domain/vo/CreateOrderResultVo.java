package com.sqx.app.mallcommerce.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单结果 VO
 */
@Data
public class CreateOrderResultVo {

    @Schema(description = "订单号（对外 orderId）")
    private String orderId;

    @Schema(description = "商品合计")
    private BigDecimal goodsAmount;

    @Schema(description = "运费")
    private BigDecimal shippingAmount;

    @Schema(description = "优惠券抵扣")
    private BigDecimal couponAmount;

    @Schema(description = "应付总额")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;
}
