package com.sqx.app.communitylife.neighbor.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** 邻里聊天消息 */
@Data
@TableName("neighbor_chat")
@Schema(description = "邻里聊天消息")
public class NeighborChat implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "消息编码（业务键）")
    @TableField("chat_code")
    private String chatCode;

    @Schema(description = "帖子ID")
    @TableField("post_id")
    private Long postId;

    @Schema(description = "帖子编码")
    @TableField("post_code")
    private String postCode;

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

    @Schema(description = "消息类型：1文本 2图片")
    @TableField("message_type")
    private Integer messageType;

    @Schema(description = "已读状态：0未读 1已读")
    @TableField("read_status")
    private Integer readStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
