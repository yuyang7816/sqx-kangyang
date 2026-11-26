package com.sqx.app.servicefulfillment.canteen.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** 移动端菜品详情 VO */
@Data
public class CanteenDishDetailVo {

    @Schema(description = "菜品ID")
    private Long id;

    @Schema(description = "菜品编码")
    private String dishCode;

    @Schema(description = "菜品名称")
    private String name;

    @Schema(description = "副标题")
    private String subtitle;

    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal originPrice;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "轮播图")
    private List<String> images;

    @Schema(description = "营养标签")
    private List<String> tags;

    @Schema(description = "营养成分")
    private List<Map<String, String>> nutrition;

    @Schema(description = "详情富文本")
    private String detail;

    @Schema(description = "是否已收藏")
    private Boolean isFavorite;
}
