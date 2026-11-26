package com.sqx.app.communitylife.neighbor.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 邻里聊天消息 VO */
@Data
public class NeighborChatVo {

    @Schema(description = "消息编码")
    private String chatCode;

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "会话对方用户ID（相对当前登录用户）")
    private Long peerUserId;

    @Schema(description = "发送者用户ID")
    private Long senderUserId;

    @Schema(description = "发送者姓名")
    private String senderName;

    @Schema(description = "发送者头像")
    private String senderAvatar;

    @Schema(description = "是否本人发送")
    private Boolean isSelf;

    @Schema(description = "消息内容（文本或媒体 JSON/URL）")
    private String content;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频")
    private Integer messageType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
