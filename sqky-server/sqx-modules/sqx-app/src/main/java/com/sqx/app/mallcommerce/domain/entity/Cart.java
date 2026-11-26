package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车
 */
@Data
@TableName("cart")
@Schema(description = "购物车")
public class Cart implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "商品ID")
    @TableField("product_id")
    private Long productId;

    @Schema(description = "商品编码（冗余）")
    @TableField("product_code")
    private String productCode;

    @Schema(description = "SKU ID")
    @TableField("sku_id")
    private Long skuId;

    @Schema(description = "SKU编码（冗余）")
    @TableField("sku_code")
    private String skuCode;

    @Schema(description = "商品名称（冗余）")
    @TableField("product_name")
    private String productName;

    @Schema(description = "商品图片（冗余）")
    @TableField("product_image")
    private String productImage;

    @Schema(description = "规格文案（冗余）")
    @TableField("spec_label")
    private String specLabel;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "是否选中：0否 1是")
    private Integer checked;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
