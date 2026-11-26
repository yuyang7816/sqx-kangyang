package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/** 多轮对话请求 */
@Data
public class ConsultationChatBo {

    @NotBlank(message = "消息不能为空")
    @Schema(description = "用户消息")
    private String message;

    @Schema(description = "最近对话历史")
    private List<Map<String, Object>> history;

    @Schema(description = "已有问诊ID（多轮更新同一条历史记录）")
    private Long consultId;
}
