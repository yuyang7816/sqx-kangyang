package com.sqx.app.help.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class HelpArticleInfoBo {

    @NotNull(message = "文章ID不能为空")
    private Long id;
}
