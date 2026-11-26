package com.sqx.app.news.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class NewsCategoryPageBo extends PageParam {
    private String categoryCode;
    private String categoryName;
    private Integer status;
}
