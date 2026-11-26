package com.sqx.app.communitybase.settings.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 设置页协议/版本信息
 */
@Data
public class SettingsAgreementVo {

    @Schema(description = "协议内容")
    private String content;

    @Schema(description = "协议标题")
    private String title;
}
