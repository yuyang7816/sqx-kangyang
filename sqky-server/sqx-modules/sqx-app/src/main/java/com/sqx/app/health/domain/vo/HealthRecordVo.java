package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 健康记录出参 */
@Data
public class HealthRecordVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "记录编码")
    private String recordCode;

    @Schema(description = "指标类型")
    private String metricType;

    @Schema(description = "数值")
    private BigDecimal value;

    @Schema(description = "收缩压")
    private Integer systolic;

    @Schema(description = "舒张压")
    private Integer diastolic;

    @Schema(description = "测量时间")
    private String recordTime;

    @Schema(description = "状态：normal/high/low")
    private String status;

    @Schema(description = "来源")
    private String source;
}
