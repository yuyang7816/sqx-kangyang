package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户优惠券
 */
@Data
@TableName("user_coupon")
@Schema(description = "用户优惠券")
public class UserCoupon implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "优惠券模板ID")
    @TableField("coupon_id")
    private Long couponId;

    @Schema(description = "优惠券编码（冗余）")
    @TableField("coupon_code")
    private String couponCode;

    @Schema(description = "优惠券名称（冗余）")
    @TableField("coupon_name")
    private String couponName;

    @Schema(description = "抵扣金额（冗余）")
    private BigDecimal amount;

    @Schema(description = "最低订单金额（冗余）")
    @TableField("min_order_amount")
    private BigDecimal minOrderAmount;

    @Schema(description = "有效期开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("valid_start")
    private LocalDateTime validStart;

    @Schema(description = "有效期结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("valid_end")
    private LocalDateTime validEnd;

    @Schema(description = "状态：1未使用 2已使用 3已过期")
    private Integer status;

    @Schema(description = "使用订单号")
    @TableField("used_order_no")
    private String usedOrderNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
