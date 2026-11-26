package com.sqx.app.communitylife.neighbor.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 管理端邻里聊天消息 */
@Data
public class NeighborChatAdminVo {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "消息编码")
    private String chatCode;

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "帖子标题")
    private String postTitle;

    @Schema(description = "发送者用户ID")
    private Long senderUserId;

    @Schema(description = "发送者姓名")
    private String senderName;

    @Schema(description = "发送者手机")
    private String senderPhone;

    @Schema(description = "接收者用户ID")
    private Long receiverUserId;

    @Schema(description = "接收者姓名")
    private String receiverName;

    @Schema(description = "接收者手机")
    private String receiverPhone;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频")
    private Integer messageType;

    @Schema(description = "会话消息条数（列表按会话聚合时有值）")
    private Integer messageCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
