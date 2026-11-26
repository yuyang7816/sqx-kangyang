package com.sqx.app.help.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpCategoryPageBo extends PageParam {

    private String categoryCode;
    private String name;
    private Integer status;
}
