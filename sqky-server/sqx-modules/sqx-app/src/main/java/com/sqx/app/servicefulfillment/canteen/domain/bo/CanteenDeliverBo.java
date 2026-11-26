package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 食堂送餐确认送达 BO */
@Data
public class CanteenDeliverBo {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "操作人")
    private String verifiedBy;
}
