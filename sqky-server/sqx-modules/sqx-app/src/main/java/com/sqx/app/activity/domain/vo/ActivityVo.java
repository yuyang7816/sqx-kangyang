package com.sqx.app.activity.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动列表/详情 VO
 */
@Data
public class ActivityVo {

    @Schema(description = "活动ID")
    private Long id;

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "组织方")
    private String organizer;

    @Schema(description = "所属社区ID，空表示平台级")
    private Long communityId;

    @Schema(description = "最大名额")
    private Integer maxCount;

    @Schema(description = "已报名人数")
    private Integer registeredCount;

    @Schema(description = "活动状态：1报名中 2名额紧张 3已结束")
    private Integer status;

    @Schema(description = "首页推荐")
    private Integer homeRecommend;

    @Schema(description = "是否已报名")
    private Boolean hasRegistered;

    @Schema(description = "报名时间（我的报名列表）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registerTime;

    @Schema(description = "参与者列表")
    private List<ActivityParticipantVo> participants;

    @Schema(description = "上架状态")
    private Integer state;

    @Schema(description = "排序")
    private Integer sort;
}
