package com.sqx.app.mallcommerce.domain.vo.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 管理端订单列表 VO */
@Data
public class AdminOrderListVo {

    private String orderNo;
    private String orderType;
    private Integer status;
    private String statusName;
    private String userPhone;
    private String receiverName;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
