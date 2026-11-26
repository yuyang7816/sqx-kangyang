package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;

import java.math.BigDecimal;

/** 管理端 SKU 保存 */
@Data
public class ProductSkuSaveBo {

    private String skuCode;
    private String productCode;
    private String specLabel;
    private String skuKey;
    private BigDecimal price;
    private Integer stock;
}
