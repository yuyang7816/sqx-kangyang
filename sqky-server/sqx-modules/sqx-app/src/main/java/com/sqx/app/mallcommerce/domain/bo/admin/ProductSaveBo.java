package com.sqx.app.mallcommerce.domain.bo.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 管理端新增商品 */
@Data
public class ProductSaveBo {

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

    @Schema(description = "轮播图JSON")
    private String images;

    @Schema(description = "展示价")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal originPrice;

    @Schema(description = "总库存")
    private Integer stock;

    @Schema(description = "详情富文本")
    private String detailHtml;

    @Schema(description = "规格JSON")
    private String specJson;

    @Schema(description = "服务保障JSON数组")
    private String assurances;

    @Schema(description = "状态：1上架 2下架")
    private Integer status;
}
