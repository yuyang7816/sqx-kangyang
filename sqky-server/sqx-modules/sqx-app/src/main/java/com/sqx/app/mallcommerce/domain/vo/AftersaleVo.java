package com.sqx.app.mallcommerce.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 售后 VO
 */
@Data
public class AftersaleVo {

    @Schema(description = "售后ID")
    private Long id;

    @Schema(description = "售后单号")
    private String aftersaleNo;

    @Schema(description = "订单号")
    private String orderId;

    @Schema(description = "售后类型")
    private String aftersaleType;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "凭证图片")
    private List<String> images;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态文案")
    private String statusName;

    @Schema(description = "退货物流单号")
    private String returnTrackingNo;

    @Schema(description = "退货快递公司")
    private String returnExpressCompany;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    @Schema(description = "申请时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "退款金额（取自订单实付）")
    private java.math.BigDecimal refundAmount;
}
