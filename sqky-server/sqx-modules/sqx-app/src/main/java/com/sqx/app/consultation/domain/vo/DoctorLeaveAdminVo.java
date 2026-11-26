package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 医生休息（管理端） */
@Data
public class DoctorLeaveAdminVo {

    private Long id;
    private String leaveCode;
    private Long doctorId;
    private String doctorName;
    private String doctorCode;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate leaveDate;

    @Schema(description = "1全天 2指定时段")
    private Integer leaveType;

    private String slotCode;
    private String reason;
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
