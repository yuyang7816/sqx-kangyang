package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 管理端每日排菜更新 BO */
@Data
public class CanteenDailyMenuUpdateBo {

    @NotNull(message = "排菜ID不能为空")
    @Schema(description = "排菜ID")
    private Long id;

    @Schema(description = "是否售罄：0否 1是")
    private Integer soldOut;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;
}
