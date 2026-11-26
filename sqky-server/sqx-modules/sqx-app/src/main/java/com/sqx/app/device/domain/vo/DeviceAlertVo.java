package com.sqx.app.device.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 移动端预警记录项 */
@Data
public class DeviceAlertVo {

    @Schema(description = "预警ID")
    private Long id;

    @Schema(description = "预警描述")
    private String description;

    @Schema(description = "预警时间")
    private String time;
}
