package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** 医生排班时段 */
@Data
@TableName("doctor_schedule")
@Schema(description = "医生排班时段")
public class DoctorSchedule implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "排班编码（业务键）")
    @TableField("schedule_code")
    private String scheduleCode;

    @Schema(description = "医生ID")
    @TableField("doctor_id")
    private Long doctorId;

    @Schema(description = "排班日期")
    @TableField("slot_date")
    private LocalDate slotDate;

    @Schema(description = "开始时间")
    @TableField("start_time")
    private LocalTime startTime;

    @Schema(description = "结束时间")
    @TableField("end_time")
    private LocalTime endTime;

    @Schema(description = "展示时段文案")
    @TableField("slot_label")
    private String slotLabel;

    @Schema(description = "可预约名额")
    private Integer capacity;

    @Schema(description = "已预约数")
    @TableField("booked_count")
    private Integer bookedCount;

    @Schema(description = "状态：1可预约 2已满 3停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
