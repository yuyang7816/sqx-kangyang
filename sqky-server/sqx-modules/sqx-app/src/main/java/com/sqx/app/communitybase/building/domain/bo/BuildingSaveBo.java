package com.sqx.app.communitybase.building.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class BuildingSaveBo {

    @Schema(description = "所属社区ID")
    @NotNull(message = "社区不能为空")
    private Long communityId;

    @Schema(description = "楼栋编码；留空自动生成")
    private String buildingCode;

    @Schema(description = "楼栋名称")
    @NotBlank(message = "楼栋名称不能为空")
    private String buildingName;

    @Schema(description = "楼层数")
    private Integer floorCount;

    @Schema(description = "状态：1正常 2停用")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;
}
