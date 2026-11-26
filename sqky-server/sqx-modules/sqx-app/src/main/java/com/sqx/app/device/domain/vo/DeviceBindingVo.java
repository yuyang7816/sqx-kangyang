package com.sqx.app.device.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 设备绑定管理出参 */
@Data
public class DeviceBindingVo {

    private Long id;
    private String bindingCode;
    private Long userId;
    private String userPhone;
    private String userName;
    private String modelCode;
    private String modelName;
    private String deviceSn;
    private String deviceType;
    private String deviceName;
    private Integer onlineStatus;
    private String lastReportTime;
    private Integer status;
    private String createTime;
}
