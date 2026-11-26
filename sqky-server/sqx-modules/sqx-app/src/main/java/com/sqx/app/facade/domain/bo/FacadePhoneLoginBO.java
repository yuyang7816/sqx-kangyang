package com.sqx.app.facade.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * UniApp 手机号登录/验证码 Facade 入参
 */
@Data
public class FacadePhoneLoginBO {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码")
    private String code;

    @Schema(description = "邀请人邀请码")
    private String invitationCode;

    @Schema(description = "邀请人邀请码（与 invitationCode 同义）")
    private String superiorInvitationCode;
}
