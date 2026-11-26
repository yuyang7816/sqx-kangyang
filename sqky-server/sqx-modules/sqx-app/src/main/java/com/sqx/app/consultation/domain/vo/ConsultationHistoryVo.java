package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 历史问诊列表项 */
@Data
public class ConsultationHistoryVo {

    @Schema(description = "问诊ID")
    private Long id;

    @Schema(description = "问诊编码")
    private String consultCode;

    @Schema(description = "日期展示")
    private String date;

    @Schema(description = "症状摘要")
    private String symptoms;

    @Schema(description = "诊断结论")
    private String conclusion;
}
