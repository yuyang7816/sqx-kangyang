package com.sqx.app.news.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class NewsCategoryInfoBo {
    @NotNull(message = "分类ID不能为空")
    private Long id;
}
