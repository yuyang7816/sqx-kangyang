package com.sqx.app.device.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 设备型号更新入参 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DeviceModelUpdateBo extends DeviceModelSaveBo {

    @Schema(description = "型号ID")
    private Long id;
}
