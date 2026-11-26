package com.sqx.app.communitylife.volunteer.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 志愿活动详情/删除 */
@Data
public class VolunteerActivityInfoBo {

    @NotNull(message = "活动ID不能为空")
    @Schema(description = "活动ID")
    private Long id;
}
