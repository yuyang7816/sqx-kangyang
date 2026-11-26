package com.sqx.app.servicefulfillment.service.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 移动端服务项目 VO */
@Data
public class ServiceItemVo {

    private Long id;
    private String serviceCode;
    private String name;
    private String icon;
    private BigDecimal price;
    private String unit;
    private String description;
}
