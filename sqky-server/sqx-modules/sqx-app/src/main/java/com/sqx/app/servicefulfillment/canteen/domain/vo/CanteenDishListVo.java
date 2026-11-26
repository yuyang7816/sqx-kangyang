package com.sqx.app.servicefulfillment.canteen.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 移动端菜品列表项 VO */
@Data
public class CanteenDishListVo {

    @Schema(description = "菜品ID")
    private Long id;

    @Schema(description = "菜品编码")
    private String dishCode;

    @Schema(description = "菜品名称")
    private String name;

    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "封面图")
    private String image;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "营养标签")
    private List<String> tags;

    @Schema(description = "是否售罄")
    private Boolean soldOut;
}
