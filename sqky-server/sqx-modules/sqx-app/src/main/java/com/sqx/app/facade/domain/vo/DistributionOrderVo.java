package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** UniApp 分销推广订单 VO */
@Data
public class DistributionOrderVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String image;

    @Schema(description = "订单金额")
    private BigDecimal amount;

    @Schema(description = "预估佣金")
    private BigDecimal commission;

    @Schema(description = "状态：pending/settled/expired")
    private String status;

    @Schema(description = "创建时间")
    private String createdAt;
}
