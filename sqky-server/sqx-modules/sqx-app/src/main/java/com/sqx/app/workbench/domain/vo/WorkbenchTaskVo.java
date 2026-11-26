package com.sqx.app.workbench.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 工作台任务项（问诊 / 上门） */
@Data
public class WorkbenchTaskVo {

    @Schema(description = "任务类型：consultation | service")
    private String type;

    @Schema(description = "业务主键：consultId 或 bookingId")
    private Long id;

    @Schema(description = "业务编码：consultCode 或 bookingNo")
    private String code;

    @Schema(description = "关联订单号（上门）")
    private String orderNo;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题/摘要")
    private String subtitle;

    @Schema(description = "状态码")
    private Integer status;

    @Schema(description = "状态文案")
    private String statusName;

    @Schema(description = "是否待履约（未完成）")
    private Boolean pending;

    @Schema(description = "预约/时段开始时间（排序用）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime slotStart;

    @Schema(description = "完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "地址（上门）")
    private String address;

    @Schema(description = "患者/用户ID")
    private Long userId;

    @Schema(description = "患者/用户姓名")
    private String userName;

    @Schema(description = "聊天未读消息数")
    private Integer unreadCount;

    @Schema(description = "挂号费/应付金额")
    private java.math.BigDecimal payAmount;

    @Schema(description = "支付状态：0无需 1待支付 2已支付 3已取消")
    private Integer payStatus;

    @Schema(description = "医生应得金额（问诊完成后）")
    private java.math.BigDecimal doctorAmount;

    @Schema(description = "结算状态：0未入账 1可提现 2已结算")
    private Integer settleStatus;

    @Schema(description = "结算状态文案")
    private String settleStatusName;

    @Schema(description = "是否仍可聊天/打电话")
    private Boolean canCommunicate;
}
