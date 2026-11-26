package com.sqx.app.workbench.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 医患聊天消息 */
@Data
public class ConsultChatVo {

    @Schema(description = "消息编码")
    private String chatCode;

    @Schema(description = "问诊ID")
    private Long consultId;

    @Schema(description = "发送者姓名")
    private String senderName;

    @Schema(description = "发送者头像")
    private String senderAvatar;

    @Schema(description = "是否本人发送")
    private Boolean isSelf;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频")
    private Integer messageType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
