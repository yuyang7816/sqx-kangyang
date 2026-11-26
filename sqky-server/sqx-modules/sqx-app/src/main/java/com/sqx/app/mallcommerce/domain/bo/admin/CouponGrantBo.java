package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 管理端：向指定用户发放优惠券 */
@Data
public class CouponGrantBo {

    @NotNull(message = "优惠券ID不能为空")
    private Long couponId;

    @NotBlank(message = "用户手机号不能为空")
    private String userPhone;
}
