package com.sqx.app.news.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class NewsCategoryVo {

    private Long id;
    private String categoryCode;

    @Schema(description = "分类名称（uniapp tabs 使用 name 字段）")
    private String name;

    @Schema(description = "分类名称（管理端表单字段）")
    private String categoryName;

    private Integer sort;
    private Integer status;
}
