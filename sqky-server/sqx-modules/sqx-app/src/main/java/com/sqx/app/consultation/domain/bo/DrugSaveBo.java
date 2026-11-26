package com.sqx.app.consultation.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/** 新增/更新药品 */
@Data
public class DrugSaveBo {

    @Schema(description = "药品ID（更新时必填）")
    private Long id;

    @Schema(description = "药品编码")
    private String drugCode;

    @NotBlank(message = "药品名称不能为空")
    @Schema(description = "药品名称")
    private String name;

    @Schema(description = "用法用量")
    private String usage;

    @Schema(description = "适应症")
    private String indication;

    @Schema(description = "注意事项")
    private String notes;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
