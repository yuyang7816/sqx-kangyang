package com.sqx.app.device.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** IoT 设备上报入参 */
@Data
public class DeviceReportBo {

    @Schema(description = "设备SN码")
    private String sn;

    @Schema(description = "设备类型/指标类型")
    private String type;

    @Schema(description = "数值")
    private BigDecimal value;

    @Schema(description = "收缩压")
    private Integer systolic;

    @Schema(description = "舒张压")
    private Integer diastolic;

    @Schema(description = "测量时间 yyyy-MM-dd HH:mm:ss")
    private String recordTime;
}
