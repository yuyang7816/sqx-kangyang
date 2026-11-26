package com.sqx.app.health.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 健康数据录入入参 */
@Data
public class HealthRecordAddBo {

    @Schema(description = "指标类型：blood_pressure/blood_sugar/heart_rate/sleep")
    private String type;

    @Schema(description = "数值")
    private BigDecimal value;

    @Schema(description = "收缩压")
    private Integer systolic;

    @Schema(description = "舒张压")
    private Integer diastolic;

    @Schema(description = "测量时间 yyyy-MM-dd HH:mm:ss")
    private String recordTime;
}
