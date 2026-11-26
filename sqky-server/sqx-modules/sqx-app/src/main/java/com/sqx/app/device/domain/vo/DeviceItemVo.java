package com.sqx.app.device.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 移动端设备列表项 */
@Data
public class DeviceItemVo {

    @Schema(description = "绑定ID")
    private Long id;

    @Schema(description = "设备名称")
    private String name;

    @Schema(description = "设备类型")
    private String type;

    @Schema(description = "是否在线")
    private Boolean online;

    @Schema(description = "绑定时间")
    private String bindTime;

    @Schema(description = "最后测量时间")
    private String lastMeasureTime;

    @Schema(description = "最后测量值")
    private String lastMeasureValue;

    @Schema(description = "最后测量状态")
    private String lastStatus;
}
