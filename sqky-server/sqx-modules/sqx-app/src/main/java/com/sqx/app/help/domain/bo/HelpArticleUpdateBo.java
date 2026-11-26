package com.sqx.app.help.domain.bo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpArticleUpdateBo extends HelpArticleSaveBo {

    @NotNull(message = "文章ID不能为空")
    private Long id;
}
