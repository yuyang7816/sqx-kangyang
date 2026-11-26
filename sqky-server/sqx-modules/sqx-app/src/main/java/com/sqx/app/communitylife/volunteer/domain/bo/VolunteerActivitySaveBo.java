package com.sqx.app.communitylife.volunteer.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 志愿活动保存 */
@Data
public class VolunteerActivitySaveBo {

    @Schema(description = "活动编码，新增可空")
    private String activityCode;

    @NotBlank(message = "活动标题不能为空")
    @Schema(description = "活动标题")
    private String title;

    @Schema(description = "封面图")
    private String cover;

    @Schema(description = "活动简介")
    private String description;

    @Schema(description = "活动详情")
    private String content;

    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "活动地点")
    private String location;

    @Schema(description = "组织方")
    private String organizer;

    @Schema(description = "所属社区ID（管理端必填；员工端由服务端按工作社区写入）")
    private Long communityId;

    @Schema(description = "发布人用户ID（员工端由服务端写入）")
    private Long publisherUserId;

    @Schema(description = "服务时长（小时）")
    private BigDecimal serviceHours;

    @Schema(description = "最大名额，0不限")
    private Integer maxCount;

    @Schema(description = "排序")
    private Integer sort;
}
