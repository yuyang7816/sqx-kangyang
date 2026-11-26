package com.sqx.app.communitybase.settings.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * App 版本信息
 */
@Data
public class SettingsVersionVo {

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "客服电话")
    private String contactPhone;
}
