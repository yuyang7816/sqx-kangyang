package com.sqx.app.marketing.points.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 积分兑换单 */
@Data
@TableName("points_exchange")
@Schema(description = "积分兑换单")
public class PointsExchange implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "兑换单号（业务键）")
    @TableField("exchange_no")
    private String exchangeNo;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "用户手机（冗余）")
    @TableField("user_phone")
    private String userPhone;

    @Schema(description = "积分商品ID")
    @TableField("product_id")
    private Long productId;

    @Schema(description = "商品编码（冗余）")
    @TableField("product_code")
    private String productCode;

    @Schema(description = "商品名称（冗余）")
    @TableField("product_name")
    private String productName;

    @Schema(description = "商品图片（冗余）")
    @TableField("product_image")
    private String productImage;

    @Schema(description = "消耗积分")
    @TableField("points_cost")
    private Integer pointsCost;

    @Schema(description = "自提核销码")
    @TableField("pickup_code")
    private String pickupCode;

    @Schema(description = "状态：pending待自提 done已完成 expired已过期")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("verify_time")
    private LocalDateTime verifyTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
