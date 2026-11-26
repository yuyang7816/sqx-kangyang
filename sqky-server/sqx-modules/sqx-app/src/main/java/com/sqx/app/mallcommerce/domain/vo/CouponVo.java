package com.sqx.app.mallcommerce.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券 VO
 */
@Data
public class CouponVo {

    @Schema(description = "用户券ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "抵扣金额")
    private BigDecimal amount;

    @Schema(description = "最低订单金额")
    private BigDecimal minOrder;

    @Schema(description = "有效期截止")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validUntil;

    @Schema(description = "状态：1未使用 2已使用 3已过期")
    private Integer status;

    @Schema(description = "使用订单号")
    private String orderNo;
}
