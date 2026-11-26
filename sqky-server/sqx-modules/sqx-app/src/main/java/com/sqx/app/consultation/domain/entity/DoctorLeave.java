package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 医生休息/停诊 */
@Data
@TableName("doctor_leave")
@Schema(description = "医生休息/停诊")
public class DoctorLeave implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("leave_code")
    private String leaveCode;

    @TableField("doctor_id")
    private Long doctorId;

    @TableField("leave_date")
    private LocalDate leaveDate;

    /** 1全天 2指定时段 */
    @TableField("leave_type")
    private Integer leaveType;

    /** 时段范围如 10:00-11:30；兼容旧值 09:00（整点一小时）；全天时为空 */
    @TableField("slot_code")
    private String slotCode;

    private String reason;

    /** 1有效 2取消 */
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
