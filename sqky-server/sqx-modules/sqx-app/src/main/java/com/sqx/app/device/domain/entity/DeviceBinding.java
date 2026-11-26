package com.sqx.app.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** IoT设备绑定 */
@Data
@TableName("device_binding")
@Schema(description = "IoT设备绑定")
public class DeviceBinding implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "绑定编码（业务键）")
    @TableField("binding_code")
    private String bindingCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "型号编码")
    @TableField("model_code")
    private String modelCode;

    @Schema(description = "型号名称")
    @TableField("model_name")
    private String modelName;

    @Schema(description = "设备SN码")
    @TableField("device_sn")
    private String deviceSn;

    @Schema(description = "设备类型")
    @TableField("device_type")
    private String deviceType;

    @Schema(description = "设备展示名")
    @TableField("device_name")
    private String deviceName;

    @Schema(description = "在线：0离线 1在线")
    @TableField("online_status")
    private Integer onlineStatus;

    @Schema(description = "最后上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("last_report_time")
    private LocalDateTime lastReportTime;

    @Schema(description = "最后测量值")
    @TableField("last_measure_value")
    private String lastMeasureValue;

    @Schema(description = "最后测量状态")
    @TableField("last_measure_status")
    private String lastMeasureStatus;

    @Schema(description = "绑定状态：1有效 2已解绑")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
