package com.sqx.app.mallcommerce.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 售后确认退款 BO（退货退款：收到退货后执行退款）
 */
@Data
public class AftersaleConfirmRefundBo {

    @Schema(description = "售后ID")
    private Long id;

    @Schema(description = "操作备注")
    private String remark;
}
