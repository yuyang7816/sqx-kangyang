package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 健康数据记录（管理端列表） */
@Data
public class HealthRecordAdminVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "记录编码")
    private String recordCode;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "指标类型")
    private String metricType;

    @Schema(description = "数值")
    private BigDecimal value;

    @Schema(description = "收缩压")
    private Integer systolic;

    @Schema(description = "舒张压")
    private Integer diastolic;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "测量时间")
    private String recordTime;

    @Schema(description = "来源：manual/device")
    private String source;

    @Schema(description = "状态：normal/high/low")
    private String status;
}
