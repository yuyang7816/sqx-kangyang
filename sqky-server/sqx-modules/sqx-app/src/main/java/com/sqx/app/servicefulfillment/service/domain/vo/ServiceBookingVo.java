package com.sqx.app.servicefulfillment.service.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 管理端预约单 VO */
@Data
public class ServiceBookingVo {

    private Long id;
    private String bookingNo;
    private String orderNo;
    private Long userId;
    private String userName;
    private String userPhone;
    private String serviceCode;
    private String serviceName;
    private String slotLabel;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookDate;

    private String contactName;
    private String contactPhone;
    private String contactAddress;
    private Integer status;
    private String statusName;
    private Integer orderStatus;
    private String orderStatusName;
    private BigDecimal payAmount;
    private String staffName;
    private String staffPhone;
    private Long staffUserId;

    private Integer reviewScore;
    private String reviewContent;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reviewTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dispatchTime;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
