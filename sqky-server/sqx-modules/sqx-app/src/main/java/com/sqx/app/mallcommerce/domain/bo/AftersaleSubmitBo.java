package com.sqx.app.mallcommerce.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 提交售后 BO
 */
@Data
public class AftersaleSubmitBo {

    @Schema(description = "订单号")
    private String orderId;

    @Schema(description = "售后类型：refund_return/refund_only")
    private String aftersaleType;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "凭证图片")
    private List<String> images;
}
