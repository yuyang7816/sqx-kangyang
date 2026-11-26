package com.sqx.app.communitylife.job.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 岗位投递记录 */
@Data
@TableName("job_application")
@Schema(description = "岗位投递记录")
public class JobApplication implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "岗位ID")
    @TableField("job_id")
    private Long jobId;

    @Schema(description = "岗位编码")
    @TableField("job_code")
    private String jobCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "用户姓名")
    @TableField("user_name")
    private String userName;

    @Schema(description = "用户手机号")
    @TableField("user_phone")
    private String userPhone;

    @Schema(description = "自我介绍")
    private String intro;

    @Schema(description = "状态：1已投递 2已查看 3已拒绝 4已录用")
    private Integer status;

    @Schema(description = "投递时间")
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
