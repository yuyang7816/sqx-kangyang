package com.sqx.app.communitylife.neighbor.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 发送聊天消息 */
@Data
public class NeighborChatSendBo {

    @NotBlank(message = "帖子编码不能为空")
    @Schema(description = "帖子编码")
    private String postCode;

    @NotBlank(message = "消息内容不能为空")
    @Schema(description = "消息内容（文本；图片为 URL；语音/视频为 JSON：url/duration/poster）")
    private String content;

    @Schema(description = "对方用户ID（发布者回复时必填，用于多人咨询分会话）")
    private Long peerUserId;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频，默认1")
    private Integer messageType;
}
