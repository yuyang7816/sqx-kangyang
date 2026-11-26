package com.sqx.app.device.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** IoT设备型号 */
@Data
@TableName("device_model")
@Schema(description = "IoT设备型号")
public class DeviceModel implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "型号编码（业务键）")
    @TableField("model_code")
    private String modelCode;

    @Schema(description = "型号名称")
    @TableField("model_name")
    private String modelName;

    @Schema(description = "设备类型")
    @TableField("device_type")
    private String deviceType;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
