package com.sqx.app.facade.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * UniApp 分销提现 Facade 入参
 */
@Data
public class FacadeWithdrawBO {

    @Schema(description = "提现金额")
    private BigDecimal amount;
}
