package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 症状标签（移动端） */
@Data
public class SymptomTagVo {

    @Schema(description = "标签ID")
    private Long id;

    @Schema(description = "标签编码")
    private String tagCode;

    @Schema(description = "症状名称")
    private String name;

    @Schema(description = "分类")
    private String category;
}
