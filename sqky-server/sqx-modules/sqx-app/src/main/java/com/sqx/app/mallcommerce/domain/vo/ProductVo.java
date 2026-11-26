package com.sqx.app.mallcommerce.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品列表 VO
 */
@Data
public class ProductVo {

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "封面图（uniapp 字段 image）")
    private String image;

    @Schema(description = "展示价")
    private BigDecimal price;

    @Schema(description = "原价/划线价")
    private BigDecimal originPrice;

    @Schema(description = "已售数量")
    private Integer sold;

    @Schema(description = "总库存")
    private Integer stock;
}
