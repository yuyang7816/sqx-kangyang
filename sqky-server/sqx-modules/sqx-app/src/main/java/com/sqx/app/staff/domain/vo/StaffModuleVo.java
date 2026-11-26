package com.sqx.app.staff.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StaffModuleVo {

    @Schema(description = "模块编码")
    private String code;

    @Schema(description = "分组：service/ops/life")
    private String group;

    @Schema(description = "模块名称")
    private String title;

    @Schema(description = "说明")
    private String desc;

    @Schema(description = "图标名（uview icon）")
    private String icon;

    @Schema(description = "角标数量")
    private Integer badge;

    @Schema(description = "移动端路径")
    private String path;
}
