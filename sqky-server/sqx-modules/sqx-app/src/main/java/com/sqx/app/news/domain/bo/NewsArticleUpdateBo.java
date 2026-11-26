package com.sqx.app.news.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
public class NewsArticleUpdateBo extends NewsArticleSaveBo {

    @NotNull(message = "文章ID不能为空")
    private Long id;
}
