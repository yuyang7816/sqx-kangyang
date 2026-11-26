package com.sqx.app.activity.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ActivityInfoBo {

    @Schema(description = "活动ID")
    @NotNull(message = "活动ID不能为空")
    private Long id;
}
