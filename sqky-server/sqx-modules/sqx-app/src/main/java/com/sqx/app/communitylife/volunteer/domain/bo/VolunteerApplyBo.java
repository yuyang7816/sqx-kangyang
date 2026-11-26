package com.sqx.app.communitylife.volunteer.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 志愿活动报名 */
@Data
public class VolunteerApplyBo {

    @NotBlank(message = "活动编码不能为空")
    @Schema(description = "活动编码")
    private String activityCode;
}
