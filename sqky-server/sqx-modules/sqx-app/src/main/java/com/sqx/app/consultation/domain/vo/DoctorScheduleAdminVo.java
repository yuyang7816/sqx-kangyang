package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** 医生排班（管理端） */
@Data
public class DoctorScheduleAdminVo {

    private Long id;
    private String scheduleCode;
    private Long doctorId;
    private String doctorName;
    private String doctorCode;
    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String slotLabel;
    private Integer capacity;
    private Integer bookedCount;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
