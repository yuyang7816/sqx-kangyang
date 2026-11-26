package com.sqx.app.communitybase.settings.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class SettingsAgreementItemVo {

    @Schema(description = "协议类型：user / privacy")
    private String type;

    @Schema(description = "协议标题（来自 sys_config.remark）")
    private String title;
}
