package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/** 问诊详情（移动端 result 页） */
@Data
public class ConsultationDetailVo {

    @Schema(description = "问诊ID")
    private Long id;

    @Schema(description = "问诊编码")
    private String consultCode;

    @Schema(description = "诊断结论")
    private String conclusion;

    @Schema(description = "可靠性百分比")
    private Integer reliability;

    @Schema(description = "症状分析")
    private String analysis;

    @Schema(description = "风险等级：low/medium/high")
    private String riskLevel;

    @Schema(description = "健康建议")
    private String advice;

    @Schema(description = "诊断结论（兼容字段）")
    private String diagnosis;

    @Schema(description = "推荐药品")
    private List<DrugRecommendVo> medications;
}
