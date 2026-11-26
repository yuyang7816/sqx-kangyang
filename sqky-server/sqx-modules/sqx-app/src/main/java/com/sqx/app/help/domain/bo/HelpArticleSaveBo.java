package com.sqx.app.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class HelpArticleSaveBo {

    @Schema(description = "文章编码，留空则系统自动生成")
    private String articleCode;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;
    private Integer isHot;
    private Integer sort;
    private Integer status;
}
