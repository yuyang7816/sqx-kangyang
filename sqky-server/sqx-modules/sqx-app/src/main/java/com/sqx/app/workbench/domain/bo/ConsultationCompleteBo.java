package com.sqx.app.workbench.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 问诊完成 */
@Data
public class ConsultationCompleteBo {

    @NotNull(message = "问诊ID不能为空")
    @Schema(description = "问诊ID")
    private Long consultId;
}
