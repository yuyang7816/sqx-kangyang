package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 预约医生 */
@Data
public class ConsultationBookBo {

    @NotNull(message = "请选择医生")
    @Schema(description = "医生ID")
    private Long doctorId;

    @NotBlank(message = "请选择预约日期")
    @Schema(description = "预约日期 yyyy-MM-dd")
    private String date;

    @NotBlank(message = "请选择时段")
    @Schema(description = "时段开始时间 HH:mm，如 09:00")
    private String startTime;

    @Schema(description = "关联问诊ID（可选）")
    private Long consultId;
}
