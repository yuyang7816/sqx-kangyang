package com.sqx.app.communitylife.volunteer.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 志愿活动 VO */
@Data
public class VolunteerActivityVo {

    private Long id;

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "封面图")
    private String cover;

    @Schema(description = "活动简介")
    private String description;

    @Schema(description = "活动详情")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "组织方")
    private String organizer;

    @Schema(description = "所属社区ID，空表示平台级")
    private Long communityId;

    @Schema(description = "服务时长")
    private BigDecimal serviceHours;

    @Schema(description = "完成后可获积分（服务时长 × biz_volunteer_points_rate）")
    private Integer rewardPoints;

    @Schema(description = "最大名额")
    private Integer maxCount;

    @Schema(description = "已报名人数")
    private Integer registeredCount;

    @Schema(description = "活动状态")
    private Integer status;

    @Schema(description = "上架状态")
    private Integer state;

    @Schema(description = "是否已报名")
    private Boolean hasApplied;

    @Schema(description = "签到核销码（本人已报名时返回）")
    private String checkinCode;

    @Schema(description = "本人签到状态：0未签到 1服务中 2已完成")
    private Integer checkinStatus;
}
