package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 预约结果 */
@Data
public class ConsultationBookVo {

    @Schema(description = "问诊ID")
    private Long consultId;

    @Schema(description = "医生姓名")
    private String doctorName;

    @Schema(description = "预约时段")
    private String slotTime;

    @Schema(description = "是否需要支付")
    private Boolean needPay;

    @Schema(description = "应付金额")
    private java.math.BigDecimal payAmount;

    @Schema(description = "商城订单号（需支付时有值）")
    private String orderId;
}
