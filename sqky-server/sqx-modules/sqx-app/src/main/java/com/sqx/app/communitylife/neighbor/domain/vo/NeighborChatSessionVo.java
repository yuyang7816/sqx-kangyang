package com.sqx.app.communitylife.neighbor.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 邻里咨询会话（按帖子 + 对方用户维度） */
@Data
public class NeighborChatSessionVo {

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "帖子标题")
    private String postTitle;

    @Schema(description = "帖子类型")
    private String postType;

    @Schema(description = "对方用户ID")
    private Long peerUserId;

    @Schema(description = "对方姓名")
    private String peerName;

    @Schema(description = "对方头像")
    private String peerAvatar;

    @Schema(description = "最近一条消息内容")
    private String lastContent;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最近消息时间")
    private LocalDateTime lastTime;

    @Schema(description = "未读条数")
    private Integer unreadCount;
}
