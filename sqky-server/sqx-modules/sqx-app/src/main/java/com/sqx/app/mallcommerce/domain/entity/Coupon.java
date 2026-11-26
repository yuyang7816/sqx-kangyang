package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板
 */
@Data
@TableName("coupon")
@Schema(description = "优惠券模板")
public class Coupon implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "优惠券编码（业务键）")
    @TableField("coupon_code")
    private String couponCode;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "抵扣金额")
    private BigDecimal amount;

    @Schema(description = "最低订单金额")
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

    @Schema(description = "发放总量，0不限")
    @TableField("total_count")
    private Integer totalCount;

    @Schema(description = "已使用数量")
    @TableField("used_count")
    private Integer usedCount;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
