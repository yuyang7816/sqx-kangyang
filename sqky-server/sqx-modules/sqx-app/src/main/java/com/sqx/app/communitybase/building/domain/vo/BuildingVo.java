package com.sqx.app.communitybase.building.domain.vo;

import com.sqx.app.communitybase.building.domain.entity.Building;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BuildingVo extends Building {

    @Schema(description = "社区名称")
    private String communityName;

    @Schema(description = "社区编码")
    private String communityCode;
}
