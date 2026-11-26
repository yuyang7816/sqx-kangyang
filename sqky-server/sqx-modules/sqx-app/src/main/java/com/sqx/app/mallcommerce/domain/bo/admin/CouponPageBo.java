package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端优惠券分页 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CouponPageBo extends PageParam {

    private String couponCode;
    private String name;
    private Integer status;
}
