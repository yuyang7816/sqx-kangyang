package com.sqx.app.marketing.member.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 成长值获取途径 */
@Data
public class GrowthWayVo {

    @Schema(description = "行为描述")
    private String action;

    @Schema(description = "成长值增量")
    private Integer growth;

    @Schema(description = "图标名")
    private String icon;

    @Schema(description = "背景色")
    private String bgColor;

    @Schema(description = "提示说明")
    private String tip;
}
