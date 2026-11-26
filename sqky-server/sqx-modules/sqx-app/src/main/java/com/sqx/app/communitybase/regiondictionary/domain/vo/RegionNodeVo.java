package com.sqx.app.communitybase.regiondictionary.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 省市区树节点
 */
@Data
@Schema(description = "省市区树节点")
public class RegionNodeVo {

    @Schema(description = "区划编码")
    private String code;

    @Schema(description = "区划名称")
    private String label;

    @Schema(description = "下级区划")
    private List<RegionNodeVo> children = new ArrayList<>();
}
