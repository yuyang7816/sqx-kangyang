package com.sqx.app.wallet.wallet.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletRechargeResultVo {

    @Schema(description = "充值订单号（用于调起 wxpay/alipay）")
    private String orderId;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "支付渠道：wxpay/alipay")
    private String payChannel;
}
