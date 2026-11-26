package com.sqx.app.communitybase.settings.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户偏好设置
 */
@Data
@TableName("user_preference")
@Schema(description = "用户偏好设置")
public class UserPreference implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "长辈模式：0关 1开")
    @TableField("elder_mode")
    private Integer elderMode;

    @Schema(description = "字号：0小 1中(默认) 2大")
    @TableField("font_size")
    private Integer fontSize;

    @Schema(description = "消息通知：0关 1开")
    @TableField("notify_enabled")
    private Integer notifyEnabled;

    @Schema(description = "健康数据家属可见：0关 1开")
    @TableField("health_visible")
    private Integer healthVisible;

    @Schema(description = "位置授权：0关 1开")
    @TableField("location_enabled")
    private Integer locationEnabled;

    @Schema(description = "消息推送：0关 1开")
    @TableField("push_enabled")
    private Integer pushEnabled;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
