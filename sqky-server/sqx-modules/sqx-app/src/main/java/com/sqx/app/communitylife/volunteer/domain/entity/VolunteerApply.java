package com.sqx.app.communitylife.volunteer.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 志愿活动报名 */
@Data
@TableName("volunteer_apply")
@Schema(description = "志愿活动报名")
public class VolunteerApply implements Serializable {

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

    @Schema(description = "签到核销码")
    @TableField("checkin_code")
    private String checkinCode;

    @Schema(description = "签到状态：0未签到 1服务中 2已完成")
    @TableField("checkin_status")
    private Integer checkinStatus;

    @Schema(description = "签到时间（开始）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("checkin_time")
    private LocalDateTime checkinTime;

    @Schema(description = "签退时间（完成）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("checkout_time")
    private LocalDateTime checkoutTime;

    @Schema(description = "实际服务时长")
    @TableField("service_hours")
    private BigDecimal serviceHours;

    @Schema(description = "状态：1已报名 2已取消")
    private Integer status;

    @Schema(description = "报名时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("apply_time")
    private LocalDateTime applyTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
