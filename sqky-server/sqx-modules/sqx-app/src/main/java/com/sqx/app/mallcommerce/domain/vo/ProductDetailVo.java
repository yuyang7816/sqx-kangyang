package com.sqx.app.mallcommerce.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品详情 VO
 */
@Data
public class ProductDetailVo {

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

    @Schema(description = "轮播图列表")
    private List<String> images;

    @Schema(description = "展示价")
    private BigDecimal price;

    @Schema(description = "原价/划线价")
    private BigDecimal originPrice;

    @Schema(description = "已售数量")
    private Integer sold;

    @Schema(description = "总库存")
    private Integer stock;

    @Schema(description = "商品详情富文本")
    private String detailHtml;

    @Schema(description = "商品详情（uniapp 字段 detail）")
    private String detail;

    @Schema(description = "规格维度")
    private List<Map<String, Object>> specs;

    @Schema(description = "SKU列表")
    private List<SkuVo> skus;

    @Schema(description = "当前用户是否已收藏")
    private Boolean isFavorite;

    @Schema(description = "服务保障标签")
    private List<String> assurances;

    @Data
    public static class SkuVo {

        @Schema(description = "SKU ID")
        private Long id;

        @Schema(description = "SKU编码")
        private String skuCode;

        @Schema(description = "规格展示文案")
        private String specLabel;

        @Schema(description = "规格组合键")
        private String skuKey;

        @Schema(description = "售价")
        private BigDecimal price;

        @Schema(description = "库存")
        private Integer stock;
    }
}
