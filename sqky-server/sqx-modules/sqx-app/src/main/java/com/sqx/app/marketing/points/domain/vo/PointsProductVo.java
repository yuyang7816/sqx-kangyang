package com.sqx.app.marketing.points.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 积分商品 VO */
@Data
public class PointsProductVo {

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "封面图")
    private String image;

    @Schema(description = "所需积分")
    private Integer points;

    @Schema(description = "所需积分（表单字段）")
    private Integer pointsCost;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "累计兑换数")
    private Integer exchangeCount;

    @Schema(description = "商品详情")
    private String detail;

    @Schema(description = "商品详情（表单字段）")
    private String detailHtml;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
