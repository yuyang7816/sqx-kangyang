package com.sqx.app.servicefulfillment.canteen.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 食堂每日排菜 */
@Data
@TableName("canteen_daily_menu")
@Schema(description = "食堂每日排菜")
public class CanteenDailyMenu implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "供应日期")
    @TableField("menu_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate menuDate;

    @Schema(description = "餐次：breakfast/lunch/dinner")
    @TableField("meal_type")
    private String mealType;

    @Schema(description = "菜品ID")
    @TableField("dish_id")
    private Long dishId;

    @Schema(description = "是否售罄：0否 1是")
    @TableField("sold_out")
    private Integer soldOut;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
