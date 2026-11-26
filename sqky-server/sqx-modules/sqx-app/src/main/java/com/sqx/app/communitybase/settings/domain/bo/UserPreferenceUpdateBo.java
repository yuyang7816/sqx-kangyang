package com.sqx.app.communitybase.settings.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户偏好更新
 */
@Data
public class UserPreferenceUpdateBo {

    @Schema(description = "长辈模式：0关 1开")
    private Integer elderMode;

    @Schema(description = "字号：0小 1中(默认) 2大")
    private Integer fontSize;

    @Schema(description = "消息通知：0关 1开")
    private Integer notifyEnabled;

    @Schema(description = "健康数据家属可见：0关 1开")
    private Integer healthVisible;

    @Schema(description = "位置授权：0关 1开")
    private Integer locationEnabled;

    @Schema(description = "消息推送：0关 1开")
    private Integer pushEnabled;
}
