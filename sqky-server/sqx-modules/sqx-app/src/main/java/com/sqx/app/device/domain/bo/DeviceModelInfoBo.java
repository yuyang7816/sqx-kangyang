package com.sqx.app.device.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 设备型号详情查询 */
@Data
public class DeviceModelInfoBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "型号ID")
    private Long id;
}
