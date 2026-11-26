package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品 SKU
 */
@Data
@TableName("product_sku")
@Schema(description = "商品SKU")
public class ProductSku implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "SKU编码（业务键）")
    @TableField("sku_code")
    private String skuCode;

    @Schema(description = "商品ID")
    @TableField("product_id")
    private Long productId;

    @Schema(description = "商品编码（冗余）")
    @TableField("product_code")
    private String productCode;

    @Schema(description = "规格展示文案")
    @TableField("spec_label")
    private String specLabel;

    @Schema(description = "规格组合键")
    @TableField("sku_key")
    private String skuKey;

    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "库存")
    private Integer stock;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
