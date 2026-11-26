package com.sqx.app.communitylife.volunteer.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 志愿服务统计 VO */
@Data
public class VolunteerStatsVo {

    @Schema(description = "累计服务时长（小时）")
    private BigDecimal totalHours;

    @Schema(description = "参与活动次数")
    private Integer activityCount;

    @Schema(description = "每小时可兑换积分（sys_config.biz_volunteer_points_rate）")
    private Integer pointsPerHour;
}
