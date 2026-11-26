package com.sqx.app.servicefulfillment.canteen.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 管理端每日排菜主键 BO */
@Data
public class CanteenDailyMenuInfoBo {

    @NotNull(message = "排菜ID不能为空")
    @Schema(description = "排菜ID")
    private Long id;
}
