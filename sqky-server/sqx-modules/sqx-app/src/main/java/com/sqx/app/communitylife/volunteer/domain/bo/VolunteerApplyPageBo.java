package com.sqx.app.communitylife.volunteer.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 志愿报名分页（管理端） */
@EqualsAndHashCode(callSuper = true)
@Data
public class VolunteerApplyPageBo extends PageParam {

    @Schema(description = "活动编码")
    private String activityCode;

    @Schema(description = "活动标题")
    private String activityTitle;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "签到状态：0未签到 1已签到")
    private Integer checkinStatus;
}
