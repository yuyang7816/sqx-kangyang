package com.sqx.app.consultation.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 问诊记录（管理端） */
@Data
public class ConsultationRecordVo {

    @Schema(description = "问诊ID")
    private Long id;

    @Schema(description = "问诊编码")
    private String consultCode;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "症状描述")
    private String description;

    @Schema(description = "症状摘要")
    private String symptomSummary;

    @Schema(description = "状态：1分析中 2已诊断 3已预约")
    private Integer status;

    @Schema(description = "诊断结论")
    private String conclusion;

    @Schema(description = "可靠性")
    private Integer reliability;

    @Schema(description = "风险等级")
    private String riskLevel;

    @Schema(description = "预约医生姓名")
    private String bookDoctorName;

    @Schema(description = "预约时段")
    private String bookSlotLabel;

    @Schema(description = "推荐药品名称列表")
    private List<String> drugNames;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
