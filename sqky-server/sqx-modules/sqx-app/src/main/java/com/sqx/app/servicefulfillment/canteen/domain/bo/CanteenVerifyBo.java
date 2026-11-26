package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 食堂备餐核销 BO */
@Data
public class CanteenVerifyBo {

    @Schema(description = "核销码")
    private String voucherCode;

    @Schema(description = "订单号（二选一）")
    private String orderNo;

    @Schema(description = "核销操作人")
    private String verifiedBy;
}
