package com.sqx.app.consultation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 问诊提交结果 */
@Data
public class ConsultationSubmitVo {

    @Schema(description = "问诊ID")
    private Long id;

    @Schema(description = "问诊编码")
    private String consultCode;
}
