package com.sqx.app.device.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 设备绑定入参 */
@Data
public class DeviceBindBo {

    @Schema(description = "设备SN码")
    private String sn;

    @Schema(description = "设备类型")
    private String type;
}
