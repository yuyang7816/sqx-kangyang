package com.sqx.app.activity.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社区活动
 */
@Data
@TableName("activity")
@Schema(description = "社区活动")
public class Activity implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "活动编码（业务键）")
    @TableField("activity_code")
    private String activityCode;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "封面图")
    private String cover;

    @Schema(description = "活动类型")
    @TableField("activity_type")
    private String activityType;

    @Schema(description = "活动简介")
    private String description;

    @Schema(description = "活动详情")
    private String content;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("start_time")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("end_time")
    private LocalDateTime endTime;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "组织方")
    private String organizer;

    @Schema(description = "所属社区ID")
    @TableField("community_id")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    @TableField("publisher_user_id")
    private Long publisherUserId;

    @Schema(description = "最大名额，0不限")
    @TableField("max_count")
    private Integer maxCount;

    @Schema(description = "已报名人数")
    @TableField("registered_count")
    private Integer registeredCount;

    @Schema(description = "活动状态：1报名中 2名额紧张 3已结束")
    private Integer status;

    @Schema(description = "首页推荐：0否 1是")
    @TableField("home_recommend")
    private Integer homeRecommend;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "上架状态：1上架 2下架")
    private Integer state;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
