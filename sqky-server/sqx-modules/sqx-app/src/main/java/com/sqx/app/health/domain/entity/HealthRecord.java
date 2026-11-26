package com.sqx.app.health.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 健康数据记录 */
@Data
@TableName("health_record")
@Schema(description = "健康数据记录")
public class HealthRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "记录编码（业务键）")
    @TableField("record_code")
    private String recordCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "指标类型")
    @TableField("metric_type")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("record_time")
    private LocalDateTime recordTime;

    @Schema(description = "来源：manual/device")
    private String source;

    @Schema(description = "设备绑定ID")
    @TableField("device_binding_id")
    private Long deviceBindingId;

    @Schema(description = "状态：normal/high/low")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
