package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 新增/更新医生休息 */
@Data
public class DoctorLeaveSaveBo {

    @Schema(description = "ID")
    private Long id;

    @NotNull(message = "请选择医生")
    @Schema(description = "医生ID")
    private Long doctorId;

    @NotNull(message = "请选择日期")
    @Schema(description = "休息日期 yyyy-MM-dd")
    private String leaveDate;

    @NotNull(message = "请选择类型")
    @Schema(description = "1全天 2指定时段")
    private Integer leaveType;

    @Schema(description = "时段范围，如 10:00-11:30；也兼容旧值 09:00（表示整点一小时）")
    private String slotCode;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "状态：1有效 2取消")
    private Integer status;

    @Schema(description = "是否通知受影响患者改约")
    private Boolean notifyPatients;
}
