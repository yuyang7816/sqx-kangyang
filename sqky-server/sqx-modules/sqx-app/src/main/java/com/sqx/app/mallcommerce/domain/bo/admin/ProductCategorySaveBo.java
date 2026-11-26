package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;

/** 管理端分类保存 */
@Data
public class ProductCategorySaveBo {

    private String categoryCode;
    private String categoryName;
    private Integer sort;
    private Integer status;
}
