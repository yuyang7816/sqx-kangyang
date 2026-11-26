package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 新增/更新症状标签 */
@Data
public class SymptomTagSaveBo {

    @Schema(description = "标签ID（更新时必填）")
    private Long id;

    @Schema(description = "标签编码（新增可空，系统自动生成）")
    private String tagCode;

    @NotBlank(message = "症状名称不能为空")
    @Schema(description = "症状名称")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
