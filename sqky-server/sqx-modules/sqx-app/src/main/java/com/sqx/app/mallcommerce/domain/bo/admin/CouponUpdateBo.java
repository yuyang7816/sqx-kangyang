package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端优惠券更新 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CouponUpdateBo extends CouponSaveBo {

    private Long id;
}
