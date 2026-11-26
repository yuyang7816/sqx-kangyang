package com.sqx.app.facade.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * UniApp 微信登录 Facade 入参
 */
@Data
public class FacadeWxLoginBO {

    @Schema(description = "微信登录 code")
    private String code;
}
