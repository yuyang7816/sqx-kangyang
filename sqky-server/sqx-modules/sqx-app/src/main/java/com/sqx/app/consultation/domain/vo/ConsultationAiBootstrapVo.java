package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "AI 问诊端配置（居民端启动用）")
public class ConsultationAiBootstrapVo {

    @Schema(description = "是否开启 AI 问诊")
    private Boolean enabled;

    @Schema(description = "聊天页首条问候语")
    private String greeting;
}
