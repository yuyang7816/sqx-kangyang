package com.sqx.app.communitylife.volunteer.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 志愿签到核销 */
@Data
public class VolunteerCheckinBo {

    @NotBlank(message = "核销码不能为空")
    @Schema(description = "签到核销码")
    private String checkinCode;
}
