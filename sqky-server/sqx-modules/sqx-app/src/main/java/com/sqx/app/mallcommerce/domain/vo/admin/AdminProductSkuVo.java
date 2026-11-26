package com.sqx.app.mallcommerce.domain.vo.admin;

import lombok.Data;

import java.math.BigDecimal;

/** 管理端 SKU VO */
@Data
public class AdminProductSkuVo {

    private Long id;
    private String skuCode;
    private Long productId;
    private String productCode;
    private String productName;
    private String specLabel;
    private String skuKey;
    private BigDecimal price;
    private Integer stock;
}
