package com.sqx.app.servicefulfillment.canteen.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "食堂送餐配置（按用户绑定社区）")
public class CanteenDeliveryConfigVo {

    @Schema(description = "社区ID")
    private Long communityId;

    @Schema(description = "送餐费（元/单）；取餐为 0")
    private BigDecimal deliveryFee;
}
