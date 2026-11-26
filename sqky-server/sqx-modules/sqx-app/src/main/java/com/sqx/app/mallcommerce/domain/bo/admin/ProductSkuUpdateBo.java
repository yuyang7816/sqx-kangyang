package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端 SKU 更新 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductSkuUpdateBo extends ProductSkuSaveBo {

    private Long id;
}
