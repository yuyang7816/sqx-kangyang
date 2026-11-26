package com.sqx.app.servicefulfillment.service.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** 上门服务时段配置 */
@Data
@TableName("service_time_slot")
@Schema(description = "上门服务时段配置")
public class ServiceTimeSlot implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "时段编码（业务键）")
    @TableField("slot_code")
    private String slotCode;

    @Schema(description = "时段文案")
    @TableField("time_label")
    private String timeLabel;

    @Schema(description = "开始时间")
    @TableField("start_time")
    private LocalTime startTime;

    @Schema(description = "结束时间")
    @TableField("end_time")
    private LocalTime endTime;

    @Schema(description = "每时段最大预约数")
    @TableField("max_capacity")
    private Integer maxCapacity;

    @Schema(description = "状态：1启用 0停用")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
