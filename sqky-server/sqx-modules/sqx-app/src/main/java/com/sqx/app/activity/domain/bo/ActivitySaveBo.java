package com.sqx.app.activity.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 新增活动
 */
@Data
public class ActivitySaveBo {

    @Schema(description = "活动编码（业务键），新增可留空自动生成")
    private String activityCode;

    @Schema(description = "活动标题")
    @NotBlank(message = "活动标题不能为空")
    private String title;

    @Schema(description = "封面图")
    private String cover;

    @Schema(description = "活动类型")
    private String activityType;

    @Schema(description = "活动简介")
    private String description;

    @Schema(description = "活动详情")
    private String content;

    @Schema(description = "开始时间")
    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "组织方")
    private String organizer;

    @Schema(description = "所属社区ID（管理端必填；员工端由服务端按工作社区写入）")
    private Long communityId;

    @Schema(description = "发布人用户ID（员工端由服务端写入）")
    private Long publisherUserId;

    @Schema(description = "最大名额，0不限")
    private Integer maxCount;

    @Schema(description = "活动状态：1报名中 2名额紧张 3已结束")
    private Integer status;

    @Schema(description = "首页推荐：0否 1是")
    private Integer homeRecommend;

    @Schema(description = "排序")
    private Integer sort;
}
