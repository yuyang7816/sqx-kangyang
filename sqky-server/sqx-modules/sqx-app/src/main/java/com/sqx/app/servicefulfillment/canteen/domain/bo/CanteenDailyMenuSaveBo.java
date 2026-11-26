package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 管理端每日排菜保存 BO */
@Data
public class CanteenDailyMenuSaveBo {

    @NotBlank(message = "供应日期不能为空")
    @Schema(description = "供应日期 yyyy-MM-dd")
    private String menuDate;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @NotBlank(message = "餐次不能为空")
    @Schema(description = "餐次：breakfast/lunch/dinner")
    private String mealType;

    @NotNull(message = "菜品不能为空")
    @Schema(description = "菜品ID")
    private Long dishId;

    @Schema(description = "是否售罄")
    private Integer soldOut;

    @Schema(description = "排序")
    private Integer sort;
}
