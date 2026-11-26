package com.sqx.app.help.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class HelpCategoryInfoBo {

    @NotNull(message = "分类ID不能为空")
    private Long id;
}
