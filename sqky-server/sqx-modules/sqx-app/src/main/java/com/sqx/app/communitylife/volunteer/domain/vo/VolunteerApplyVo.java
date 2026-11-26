package com.sqx.app.communitylife.volunteer.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 志愿报名 VO（管理端） */
@Data
public class VolunteerApplyVo {

    private Long id;

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
    private String activityTitle;

    @Schema(description = "活动封面")
    private String cover;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "签到核销码")
    private String checkinCode;

    @Schema(description = "签到状态")
    private Integer checkinStatus;

    @Schema(description = "服务时长")
    private BigDecimal serviceHours;

    @Schema(description = "完成后可获积分")
    private Integer rewardPoints;

    @Schema(description = "状态：1已报名 2已取消；结合 checkinStatus 展示")
    private Integer status;

    @Schema(description = "签到状态文案")
    private String statusName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkinTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkoutTime;
}
