package com.sqx.app.activity.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动报名记录
 */
@Data
@TableName("activity_registration")
@Schema(description = "活动报名记录")
public class ActivityRegistration implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "活动ID")
    @TableField("activity_id")
    private Long activityId;

    @Schema(description = "活动编码")
    @TableField("activity_code")
    private String activityCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "用户姓名")
    @TableField("user_name")
    private String userName;

    @Schema(description = "用户手机号")
    @TableField("user_phone")
    private String userPhone;

    @Schema(description = "状态：1已报名 2已取消")
    private Integer status;

    @Schema(description = "报名时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("register_time")
    private LocalDateTime registerTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
