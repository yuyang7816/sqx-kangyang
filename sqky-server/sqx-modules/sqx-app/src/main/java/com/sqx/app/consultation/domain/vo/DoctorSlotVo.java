package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 医生排班时段（移动端） */
@Data
public class DoctorSlotVo {

    @Schema(description = "时段编码，如 09:00")
    private String code;

    @Schema(description = "排班日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "展示时段，如 09:00-10:00")
    private String time;

    @Schema(description = "是否休息/停诊")
    private Boolean rest;

    @Schema(description = "是否不可选（已约/休息/过期）")
    private Boolean full;
}
