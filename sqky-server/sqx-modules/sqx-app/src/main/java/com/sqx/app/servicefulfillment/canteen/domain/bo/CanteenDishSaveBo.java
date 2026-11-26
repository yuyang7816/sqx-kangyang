package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/** 管理端菜品保存 BO */
@Data
public class CanteenDishSaveBo {

    @Schema(description = "菜品编码（新增可空自动生成）")
    private String dishCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @NotBlank(message = "菜品名称不能为空")
    @Schema(description = "菜品名称")
    private String name;

    @Schema(description = "副标题")
    private String subtitle;

    @NotBlank(message = "分类不能为空")
    @Schema(description = "分类")
    private String category;

    @NotBlank(message = "餐次不能为空")
    @Schema(description = "餐次")
    private String mealType;

    @NotNull(message = "价格不能为空")
    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal originPrice;

    @Schema(description = "封面图")
    private String coverImage;

    @Schema(description = "轮播图JSON")
    private String images;

    @Schema(description = "营养标签JSON")
    private String tags;

    @Schema(description = "营养成分JSON")
    private String nutrition;

    @Schema(description = "详情富文本")
    private String detail;

    @Schema(description = "上架状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
