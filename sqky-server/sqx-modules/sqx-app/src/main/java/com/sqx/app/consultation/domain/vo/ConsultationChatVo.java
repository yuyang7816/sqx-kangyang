package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 多轮对话响应 */
@Data
public class ConsultationChatVo {

    @Schema(description = "AI 回复内容")
    private String reply;

    @Schema(description = "关联问诊记录ID（写入历史后返回）")
    private Long consultId;
}
