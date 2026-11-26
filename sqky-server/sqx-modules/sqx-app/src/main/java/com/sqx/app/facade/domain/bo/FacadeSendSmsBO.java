package com.sqx.app.facade.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * UniApp 发送短信 Facade 入参
 */
@Data
public class FacadeSendSmsBO {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "业务码，默认 common")
    private String bizCode;
}
