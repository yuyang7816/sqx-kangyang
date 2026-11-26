package com.sqx.app.mallcommerce.domain.bo.admin;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端分类更新 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProductCategoryUpdateBo extends ProductCategorySaveBo {

    private Long id;
}
