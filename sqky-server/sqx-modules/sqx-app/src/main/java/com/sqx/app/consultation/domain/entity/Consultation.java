package com.sqx.app.consultation.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/** AI 问诊记录 */
@Data
@TableName("consultation")
@Schema(description = "AI 问诊记录")
public class Consultation implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "问诊编码（业务键）")
    @TableField("consult_code")
    private String consultCode;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "症状描述")
    private String description;

    @Schema(description = "症状摘要")
    @TableField("symptom_summary")
    private String symptomSummary;

    @Schema(description = "状态：1分析中 2已诊断 3已预约 4已完成")
    private Integer status;

    @Schema(description = "AI 诊断结论")
    private String conclusion;

    @Schema(description = "可靠性百分比")
    private Integer reliability;

    @Schema(description = "症状分析")
    private String analysis;

    @Schema(description = "风险等级：low/medium/high")
    @TableField("risk_level")
    private String riskLevel;

    @Schema(description = "健康建议")
    private String advice;

    @Schema(description = "预约医生ID")
    @TableField("book_doctor_id")
    private Long bookDoctorId;

    @Schema(description = "预约排班ID")
    @TableField("book_schedule_id")
    private Long bookScheduleId;

    @Schema(description = "预约时间")
    @TableField("book_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime bookTime;

    @Schema(description = "医生完成时间")
    @TableField("complete_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @Schema(description = "关联商城订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "应付挂号费")
    @TableField("pay_amount")
    private java.math.BigDecimal payAmount;

    @Schema(description = "支付状态：0无需/未发起 1待支付 2已支付 3已取消")
    @TableField("pay_status")
    private Integer payStatus;

    @Schema(description = "入账时医生实得比例快照")
    @TableField("commission_rate")
    private java.math.BigDecimal commissionRate;

    @Schema(description = "医生应得金额")
    @TableField("doctor_amount")
    private java.math.BigDecimal doctorAmount;

    @Schema(description = "平台佣金金额")
    @TableField("platform_amount")
    private java.math.BigDecimal platformAmount;

    @Schema(description = "结算状态：0未入账 1可提现 2已结算")
    @TableField("settle_status")
    private Integer settleStatus;

    @Schema(description = "入账/可提现时间")
    @TableField("settle_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime settleTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
