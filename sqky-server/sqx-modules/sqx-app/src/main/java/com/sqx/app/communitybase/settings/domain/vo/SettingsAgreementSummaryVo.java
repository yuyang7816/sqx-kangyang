package com.sqx.app.communitybase.settings.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class SettingsAgreementSummaryVo {

    @Schema(description = "登录页协议前缀文案（sys_config.login_agreement_prefix）")
    private String prefix;

    @Schema(description = "登录页协议连接词（sys_config.login_agreement_conj）")
    private String conjunction;

    @Schema(description = "协议条目")
    private List<SettingsAgreementItemVo> items;
}
