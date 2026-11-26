package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/** 新增/更新排班 */
@Data
public class DoctorScheduleSaveBo {

    @Schema(description = "排班ID")
    private Long id;

    @Schema(description = "排班编码")
    private String scheduleCode;

    @NotNull(message = "请选择医生")
    @Schema(description = "医生ID")
    private Long doctorId;

    @NotNull(message = "排班日期不能为空")
    @Schema(description = "排班日期")
    private LocalDate slotDate;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间")
    private LocalTime endTime;

    @Schema(description = "展示时段文案")
    private String slotLabel;

    @Schema(description = "可预约名额")
    private Integer capacity;

    @Schema(description = "状态：1可预约 2已满 3停用")
    private Integer status;
}
