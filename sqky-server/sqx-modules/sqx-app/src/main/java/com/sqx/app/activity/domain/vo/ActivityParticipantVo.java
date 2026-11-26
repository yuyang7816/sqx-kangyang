package com.sqx.app.activity.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 活动参与者
 */
@Data
public class ActivityParticipantVo {

    @Schema(description = "用户姓名")
    private String name;

    @Schema(description = "头像")
    private String avatar;
}
