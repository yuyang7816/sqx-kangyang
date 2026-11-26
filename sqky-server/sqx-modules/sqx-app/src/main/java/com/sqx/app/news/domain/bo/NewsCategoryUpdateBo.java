package com.sqx.app.news.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class NewsCategoryUpdateBo extends NewsCategorySaveBo {
    @NotNull(message = "分类ID不能为空")
    private Long id;
}
