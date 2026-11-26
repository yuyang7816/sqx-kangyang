package com.sqx.app.help.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpCategoryUpdateBo extends HelpCategorySaveBo {

    @NotNull(message = "分类ID不能为空")
    private Long id;
}
