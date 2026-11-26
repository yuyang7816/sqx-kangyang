package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 管理端医患聊天消息 */
@Data
public class ConsultChatAdminVo {

    @Schema(description = "消息编码")
    private String chatCode;

    @Schema(description = "问诊ID")
    private Long consultId;

    @Schema(description = "问诊编码")
    private String consultCode;

    @Schema(description = "发送者用户ID")
    private Long senderUserId;

    @Schema(description = "发送者姓名")
    private String senderName;

    @Schema(description = "接收者用户ID")
    private Long receiverUserId;

    @Schema(description = "接收者姓名")
    private String receiverName;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频")
    private Integer messageType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
