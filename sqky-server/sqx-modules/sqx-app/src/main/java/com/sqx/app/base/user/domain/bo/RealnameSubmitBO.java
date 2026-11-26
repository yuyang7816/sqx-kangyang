package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 实名认证提交
 */
@Data
public class RealnameSubmitBO {

    @Schema(description = "真实姓名")
    @NotBlank(message = "真实姓名不能为空")
    private String name;

    @Schema(description = "身份证号")
    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    @Schema(description = "身份证正面照")
    @NotBlank(message = "请上传身份证正面")
    private String idFront;

    @Schema(description = "身份证背面照")
    @NotBlank(message = "请上传身份证背面")
    private String idBack;
}
