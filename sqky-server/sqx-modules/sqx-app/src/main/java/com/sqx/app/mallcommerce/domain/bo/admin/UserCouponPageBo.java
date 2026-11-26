package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端用户券使用记录分页（P2） */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserCouponPageBo extends PageParam {

    private String couponCode;
    private String couponName;
    private String userPhone;
    private Integer status;
}
