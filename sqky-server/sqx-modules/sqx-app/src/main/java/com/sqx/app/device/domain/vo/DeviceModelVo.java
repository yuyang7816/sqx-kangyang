package com.sqx.app.device.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 设备型号出参 */
@Data
public class DeviceModelVo {

    private Long id;
    private String modelCode;
    private String modelName;
    private String deviceType;
    private String brand;
    private String description;
    private Integer status;
}
