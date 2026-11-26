package com.sqx.app.mallcommerce.domain.vo.admin;

import lombok.Data;

/** 管理端分类 VO */
@Data
public class AdminProductCategoryVo {

    private Long id;
    private String categoryCode;
    private String categoryName;
    private Integer sort;
    private Integer status;
}
