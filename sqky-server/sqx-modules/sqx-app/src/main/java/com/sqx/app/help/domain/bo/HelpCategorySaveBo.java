package com.sqx.app.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class HelpCategorySaveBo {

    @Schema(description = "分类编码；留空自动生成")
    private String categoryCode;

    @NotBlank(message = "分类名称不能为空")
    private String name;

    private String icon;
    private String color;
    private Integer sort;
    private Integer status;
}
