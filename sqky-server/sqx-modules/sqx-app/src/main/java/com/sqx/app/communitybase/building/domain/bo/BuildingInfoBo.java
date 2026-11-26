package com.sqx.app.communitybase.building.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BuildingInfoBo {

    @Schema(description = "楼栋ID")
    @NotNull(message = "楼栋ID不能为空")
    private Long id;
}
