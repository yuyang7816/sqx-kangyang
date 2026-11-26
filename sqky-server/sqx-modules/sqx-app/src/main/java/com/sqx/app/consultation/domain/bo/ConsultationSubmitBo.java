package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 提交问诊 */
@Data
public class ConsultationSubmitBo {

    @NotBlank(message = "请描述您的症状")
    @Schema(description = "症状描述")
    private String description;
}
