package com.sqx.app.mallcommerce.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单发货 BO
 */
@Data
public class OrderShipBo {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "物流公司")
    private String company;

    @Schema(description = "物流单号")
    private String trackingNo;
}
