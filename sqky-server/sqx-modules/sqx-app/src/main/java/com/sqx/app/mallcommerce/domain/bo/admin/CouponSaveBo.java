package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 管理端优惠券保存 */
@Data
public class CouponSaveBo {

    private String couponCode;
    private String name;
    private BigDecimal amount;
    private BigDecimal minOrderAmount;
    private LocalDateTime validStart;
    private LocalDateTime validEnd;
    private Integer totalCount;
    private Integer status;
}
