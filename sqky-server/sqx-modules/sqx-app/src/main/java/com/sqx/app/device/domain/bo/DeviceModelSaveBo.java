package com.sqx.app.device.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 设备型号保存入参 */
@Data
public class DeviceModelSaveBo {

    @Schema(description = "型号编码；留空自动生成")
    private String modelCode;

    @NotBlank(message = "型号名称不能为空")
    @Schema(description = "型号名称")
    private String modelName;

    @NotBlank(message = "设备类型不能为空")
    @Schema(description = "设备类型")
    private String deviceType;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
