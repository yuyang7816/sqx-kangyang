package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/** 我的预约 */
@Data
public class ConsultationAppointmentVo {

    @Schema(description = "问诊/预约记录ID")
    private Long id;

    @Schema(description = "问诊编码")
    private String consultCode;

    @Schema(description = "医生姓名")
    private String doctorName;

    @Schema(description = "科室/职称")
    private String doctorTitle;

    @Schema(description = "医生联系电话（绑定账号）")
    private String doctorPhone;

    @Schema(description = "预约时段")
    private String slotLabel;

    @Schema(description = "预约日期")
    private String slotDate;

    @Schema(description = "状态：3已预约")
    private Integer status;

    @Schema(description = "状态文案")
    private String statusText;

    @Schema(description = "关联症状摘要")
    private String symptomSummary;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约提交时间")
    private LocalDateTime bookTime;

    @Schema(description = "聊天未读消息数")
    private Integer unreadCount;

    @Schema(description = "应付金额")
    private java.math.BigDecimal payAmount;

    @Schema(description = "支付状态：0无需 1待支付 2已支付 3已取消")
    private Integer payStatus;

    @Schema(description = "关联订单号")
    private String orderNo;

    @Schema(description = "是否仍可聊天/打电话")
    private Boolean canCommunicate;
}
