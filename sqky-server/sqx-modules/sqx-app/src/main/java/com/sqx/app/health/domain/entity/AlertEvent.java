package com.sqx.app.health.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 健康预警事件 */
@Data
@TableName("alert_event")
@Schema(description = "健康预警事件")
public class AlertEvent implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "事件编码（业务键）")
    @TableField("event_code")
    private String eventCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "规则ID")
    @TableField("rule_id")
    private Long ruleId;

    @Schema(description = "规则编码")
    @TableField("rule_code")
    private String ruleCode;

    @Schema(description = "指标类型")
    @TableField("metric_type")
    private String metricType;

    @Schema(description = "触发值描述")
    @TableField("trigger_value")
    private String triggerValue;

    @Schema(description = "预警消息")
    private String message;

    @Schema(description = "已读：0否 1是")
    @TableField("read_status")
    private Integer readStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
