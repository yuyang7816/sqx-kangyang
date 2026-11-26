package com.sqx.app.wallet.wallet.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class WalletRechargeBo {

    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "1.00", message = "单次充值不少于1元")
    @Schema(description = "充值金额（元）")
    private BigDecimal amount;

    @Schema(description = "支付渠道：alipay/wxpay，创建待支付订单后前端拉起收银台")
    private String payChannel;
}
