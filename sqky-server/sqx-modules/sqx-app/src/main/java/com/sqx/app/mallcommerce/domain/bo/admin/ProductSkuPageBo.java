package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端 SKU 分页 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductSkuPageBo extends PageParam {

    /** 商品编码（业务键筛选项） */
    private String productCode;
    private String skuCode;
}
