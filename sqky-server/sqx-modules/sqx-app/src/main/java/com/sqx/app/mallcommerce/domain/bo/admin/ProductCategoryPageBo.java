package com.sqx.app.mallcommerce.domain.bo.admin;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端分类分页 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductCategoryPageBo extends PageParam {

    private String categoryCode;
    private String categoryName;
    private Integer status;
}
