package com.sqx.app.communitybase.building.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class BuildingUpdateBo extends BuildingSaveBo {

    @Schema(description = "楼栋ID")
    @NotNull(message = "楼栋ID不能为空")
    private Long id;
}
