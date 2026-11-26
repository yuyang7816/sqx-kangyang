package com.sqx.app.servicefulfillment.canteen.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端餐饮订单分页 BO */
@EqualsAndHashCode(callSuper = true)
@Data
public class CanteenOrderPageBo extends PageParam {

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "核销码")
    private String voucherCode;

    @Schema(description = "用餐日期")
    private String mealDate;

    @Schema(description = "餐次")
    private String mealType;

    @Schema(description = "履约方式：pickup/delivery")
    private String fulfillType;

    @Schema(description = "核销状态：0未核销 1已核销")
    private Integer voucherStatus;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "仅已支付可核销/已完成订单（排除待付款、已取消）")
    private Boolean paidOnly;
}
