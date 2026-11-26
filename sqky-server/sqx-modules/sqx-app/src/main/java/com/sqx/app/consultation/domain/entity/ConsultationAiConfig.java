package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** AI 问诊参数配置 */
@Data
@TableName("consultation_ai_config")
@Schema(description = "AI 问诊参数配置")
public class ConsultationAiConfig implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "配置键（业务键）")
    @TableField("config_key")
    private String configKey;

    @Schema(description = "配置名称")
    @TableField("config_name")
    private String configName;

    @Schema(description = "配置值")
    @TableField("config_value")
    private String configValue;

    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
