package com.sqx.app.mallcommerce.domain.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 管理端优惠券 VO */
@Data
public class AdminCouponVo {

    private Long id;
    private String couponCode;
    private String name;
    private BigDecimal amount;
    private BigDecimal minOrderAmount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStart;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEnd;
    private Integer totalCount;
    private Integer usedCount;
    private Integer status;
}
