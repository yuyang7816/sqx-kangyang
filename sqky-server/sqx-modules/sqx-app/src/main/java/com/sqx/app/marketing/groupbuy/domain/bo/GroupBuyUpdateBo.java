package com.sqx.app.marketing.groupbuy.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class GroupBuyUpdateBo {

    private Long id;
    private String activityCode;
    private String name;
    private String type;
    private Long productId;
    private String image;
    private BigDecimal originalPrice;
    private BigDecimal groupPrice;
    private BigDecimal seckillPrice;
    private Integer groupSize;
    private Integer seckillTotal;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer sort;
}
