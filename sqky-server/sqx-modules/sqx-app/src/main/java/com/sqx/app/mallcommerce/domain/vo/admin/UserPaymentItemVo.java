package com.sqx.app.mallcommerce.domain.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 用户支付明细（支付成功 / 退款等） */
@Data
public class UserPaymentItemVo {

    @Schema(description = "明细类型：pay支付 / refund退款")
    private String itemType;

    @Schema(description = "明细类型文案")
    private String itemTypeName;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "售后单号（退款时有）")
    private String aftersaleNo;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "支付方式")
    private String payMethod;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "状态文案")
    private String statusName;

    @Schema(description = "说明")
    private String title;

    @Schema(description = "第三方支付流水号")
    private String payTradeNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "发生时间")
    private LocalDateTime occurTime;
}
