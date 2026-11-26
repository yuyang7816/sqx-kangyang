package com.sqx.app.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class HelpCategoryVo {

    private Long id;

    @Schema(description = "分类编码")
    private String categoryCode;

    private String name;
    private String icon;
    private String color;
    private Integer sort;
    private Integer status;
}
