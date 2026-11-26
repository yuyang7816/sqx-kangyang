package com.sqx.app.consultation.ai;

import lombok.Data;

import java.util.List;

/**
 * AI 问诊分析结果
 */
@Data
public class ConsultationAiResult {

    /** 诊断结论 */
    private String conclusion;

    /** 可靠性 0-100 */
    private Integer reliability;

    /** 症状分析 HTML/文本 */
    private String analysis;

    /** 风险等级 low/medium/high */
    private String riskLevel;

    /** 健康建议 */
    private String advice;

    /** 推荐药品编码列表 */
    private List<String> drugCodes;
}
