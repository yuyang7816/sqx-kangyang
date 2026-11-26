package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 管理端菜品更新 BO */
@Data
public class CanteenDishUpdateBo extends CanteenDishSaveBo {

    @NotNull(message = "菜品ID不能为空")
    @Schema(description = "菜品ID")
    private Long id;
}
