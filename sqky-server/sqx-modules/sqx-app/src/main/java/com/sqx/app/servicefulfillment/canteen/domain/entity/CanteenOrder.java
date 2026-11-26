package com.sqx.app.servicefulfillment.canteen.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 食堂订餐扩展 */
@Data
@TableName("canteen_order")
@Schema(description = "食堂订餐扩展")
public class CanteenOrder implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联商城订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "用餐日期")
    @TableField("meal_date")
    private LocalDate mealDate;

    @Schema(description = "餐次")
    @TableField("meal_type")
    private String mealType;

    @Schema(description = "履约方式：pickup到店取餐核销 delivery送餐上门")
    @TableField("fulfill_type")
    private String fulfillType;

    @Schema(description = "菜品摘要")
    @TableField("dish_summary")
    private String dishSummary;

    @Schema(description = "核销码")
    @TableField("voucher_code")
    private String voucherCode;

    @Schema(description = "核销状态：0未核销 1已核销")
    @TableField("voucher_status")
    private Integer voucherStatus;

    @Schema(description = "凭证有效期")
    @TableField("valid_until")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validUntil;

    @Schema(description = "核销时间")
    @TableField("verified_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedTime;

    @Schema(description = "核销操作人")
    @TableField("verified_by")
    private String verifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
