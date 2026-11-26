package com.sqx.app.servicefulfillment.service.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 管理端服务派单 BO */
@Data
public class ServiceAcceptBo {

    @Schema(description = "预约单号")
    private String bookingNo;

    @Schema(description = "订单号（二选一）")
    private String orderNo;

    @Schema(description = "指派服务人员姓名（选上门员账号时可自动带出）")
    private String staffName;

    @Schema(description = "指派服务人员电话（选上门员账号时可自动带出）")
    private String staffPhone;

    @Schema(description = "指派上门员用户ID（优先绑定账号）")
    private Long staffUserId;
}
