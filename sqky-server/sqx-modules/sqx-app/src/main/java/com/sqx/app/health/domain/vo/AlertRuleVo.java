package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 预警规则出参 */
@Data
public class AlertRuleVo {

    private Long id;
    private String ruleCode;
    private String ruleName;
    private String metricType;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private Integer minSystolic;
    private Integer maxSystolic;
    private Integer minDiastolic;
    private Integer maxDiastolic;

    @Schema(description = "预警级别：1一般 2严重")
    private Integer alertLevel;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
