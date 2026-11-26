package com.sqx.app.communitybase.building.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BuildingPageBo extends PageParam {

    @Schema(description = "楼栋编码")
    private String buildingCode;

    @Schema(description = "楼栋名称")
    private String buildingName;

    @Schema(description = "社区名称")
    private String communityName;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "状态：1正常 2停用")
    private Integer status;
}
