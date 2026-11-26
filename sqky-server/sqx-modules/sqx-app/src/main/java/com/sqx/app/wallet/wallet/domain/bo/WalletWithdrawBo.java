package com.sqx.app.wallet.wallet.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class WalletWithdrawBo {

    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", message = "提现金额无效")
    @Schema(description = "提现金额（元）")
    private BigDecimal amount;

    @Schema(description = "提现账户类型：1支付宝 2微信（与收款账户一致），默认1")
    private Integer accountType;
}
