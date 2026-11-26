package com.sqx.app.servicefulfillment.service.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 管理端服务项目 VO */
@Data
public class ServiceItemAdminVo {

    private Long id;
    private String serviceCode;
    private String name;
    private String icon;
    private BigDecimal price;
    private String unit;
    private Integer durationHours;
    private String description;
    private Integer status;
    private Integer sort;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
