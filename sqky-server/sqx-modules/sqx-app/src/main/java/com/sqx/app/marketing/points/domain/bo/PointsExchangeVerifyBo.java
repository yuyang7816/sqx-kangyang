package com.sqx.app.marketing.points.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PointsExchangeVerifyBo {

    @Schema(description = "兑换单号")
    private String exchangeNo;

    @Schema(description = "自提核销码")
    private String pickupCode;
}
