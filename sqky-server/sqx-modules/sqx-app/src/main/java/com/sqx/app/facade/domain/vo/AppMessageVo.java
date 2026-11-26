package com.sqx.app.facade.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * UniApp 消息列表项
 */
@Data
public class AppMessageVo {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "消息分类：system/health/order/activity/realname")
    private String type;

    @Schema(description = "业务子类型")
    private String subType;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "是否已读")
    private Boolean isRead;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "关联活动ID")
    private Long activityId;

    @Schema(description = "关联订单号/ID")
    private String orderId;

    @Schema(description = "家属绑定请求ID")
    private String requestId;

    @Schema(description = "关联目标ID")
    private String targetId;

    @Schema(description = "跳转链接")
    private String url;
}
