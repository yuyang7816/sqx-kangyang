package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 医患问诊文字聊天 */
@Data
@TableName("consult_chat")
@Schema(description = "医患问诊文字聊天")
public class ConsultChat implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "消息编码（业务键）")
    @TableField("chat_code")
    private String chatCode;

    @Schema(description = "问诊ID")
    @TableField("consult_id")
    private Long consultId;

    @Schema(description = "问诊编码")
    @TableField("consult_code")
    private String consultCode;

    @Schema(description = "发送者用户ID")
    @TableField("sender_user_id")
    private Long senderUserId;

    @Schema(description = "发送者姓名")
    @TableField("sender_name")
    private String senderName;

    @Schema(description = "接收者用户ID")
    @TableField("receiver_user_id")
    private Long receiverUserId;

    @Schema(description = "接收者姓名")
    @TableField("receiver_name")
    private String receiverName;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型：1文本 2图片 3语音 4视频")
    @TableField("message_type")
    private Integer messageType;

    @Schema(description = "已读状态：0未读 1已读")
    @TableField("read_status")
    private Integer readStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
