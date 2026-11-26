package com.sqx.app.servicefulfillment.canteen.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 食堂菜品 */
@Data
@TableName("canteen_dish")
@Schema(description = "食堂菜品")
public class CanteenDish implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "菜品编码（业务键）")
    @TableField("dish_code")
    private String dishCode;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "菜品名称")
    private String name;

    @Schema(description = "副标题")
    private String subtitle;

    @Schema(description = "分类：hot/cold/staple/soup")
    private String category;

    @Schema(description = "餐次：breakfast/lunch/dinner")
    @TableField("meal_type")
    private String mealType;

    @Schema(description = "售价")
    private BigDecimal price;

    @Schema(description = "原价")
    @TableField("origin_price")
    private BigDecimal originPrice;

    @Schema(description = "封面图")
    @TableField("cover_image")
    private String coverImage;

    @Schema(description = "轮播图JSON")
    private String images;

    @Schema(description = "营养标签JSON")
    private String tags;

    @Schema(description = "营养成分JSON")
    private String nutrition;

    @Schema(description = "详情富文本")
    private String detail;

    @Schema(description = "上架状态：1上架 0下架")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
