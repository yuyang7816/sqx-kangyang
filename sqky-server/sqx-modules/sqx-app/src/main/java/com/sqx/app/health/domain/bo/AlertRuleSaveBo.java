package com.sqx.app.health.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/** 预警规则保存入参 */
@Data
public class AlertRuleSaveBo {

    @Schema(description = "规则编码；留空自动生成")
    private String ruleCode;

    @NotBlank(message = "规则名称不能为空")
    @Schema(description = "规则名称")
    private String ruleName;

    @NotBlank(message = "指标类型不能为空")
    @Schema(description = "指标类型")
    private String metricType;

    @Schema(description = "数值下限")
    private BigDecimal minValue;

    @Schema(description = "数值上限")
    private BigDecimal maxValue;

    @Schema(description = "收缩压下限")
    private Integer minSystolic;

    @Schema(description = "收缩压上限")
    private Integer maxSystolic;

    @Schema(description = "舒张压下限")
    private Integer minDiastolic;

    @Schema(description = "舒张压上限")
    private Integer maxDiastolic;

    @Schema(description = "预警级别：1一般 2严重")
    private Integer alertLevel;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
