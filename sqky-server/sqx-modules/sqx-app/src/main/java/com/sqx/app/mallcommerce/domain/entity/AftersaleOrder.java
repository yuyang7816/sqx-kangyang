package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 售后订单
 */
@Data
@TableName("aftersale_order")
@Schema(description = "售后订单")
public class AftersaleOrder implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "售后单号（业务键）")
    @TableField("aftersale_no")
    private String aftersaleNo;

    @Schema(description = "订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "订单号（冗余）")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "售后类型：refund_return/refund_only")
    @TableField("aftersale_type")
    private String aftersaleType;

    @Schema(description = "售后原因")
    private String reason;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "凭证图片JSON")
    private String images;

    @Schema(description = "状态：applying/approved/returning/refunded/rejected")
    private String status;

    @Schema(description = "退货物流单号")
    @TableField("return_tracking_no")
    private String returnTrackingNo;

    @Schema(description = "退货快递公司")
    @TableField("return_express_company")
    private String returnExpressCompany;

    @Schema(description = "审核备注")
    @TableField("audit_remark")
    private String auditRemark;

    @Schema(description = "审核时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("audit_time")
    private LocalDateTime auditTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
