package com.sqx.app.workbench.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 医患聊天发送 */
@Data
public class ConsultChatSendBo {

    @NotNull(message = "问诊ID不能为空")
    @Schema(description = "问诊ID")
    private Long consultId;

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频；图片/语音/视频时 content 为文件URL或语音JSON")
    private Integer messageType;
}
