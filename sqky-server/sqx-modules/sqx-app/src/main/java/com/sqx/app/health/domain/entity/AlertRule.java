package com.sqx.app.health.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 健康预警规则 */
@Data
@TableName("alert_rule")
@Schema(description = "健康预警规则")
public class AlertRule implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "规则编码（业务键）")
    @TableField("rule_code")
    private String ruleCode;

    @Schema(description = "规则名称")
    @TableField("rule_name")
    private String ruleName;

    @Schema(description = "指标类型")
    @TableField("metric_type")
    private String metricType;

    @Schema(description = "数值下限")
    @TableField("min_value")
    private BigDecimal minValue;

    @Schema(description = "数值上限")
    @TableField("max_value")
    private BigDecimal maxValue;

    @Schema(description = "收缩压下限")
    @TableField("min_systolic")
    private Integer minSystolic;

    @Schema(description = "收缩压上限")
    @TableField("max_systolic")
    private Integer maxSystolic;

    @Schema(description = "舒张压下限")
    @TableField("min_diastolic")
    private Integer minDiastolic;

    @Schema(description = "舒张压上限")
    @TableField("max_diastolic")
    private Integer maxDiastolic;

    @Schema(description = "预警级别：1一般 2严重")
    @TableField("alert_level")
    private Integer alertLevel;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
