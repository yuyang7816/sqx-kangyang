package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 管理端菜品详情/删除 BO */
@Data
public class CanteenDishInfoBo {

    @NotNull(message = "菜品ID不能为空")
    @Schema(description = "菜品ID")
    private Long id;
}
