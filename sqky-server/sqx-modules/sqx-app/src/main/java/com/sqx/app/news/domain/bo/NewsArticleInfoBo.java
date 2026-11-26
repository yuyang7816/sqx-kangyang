package com.sqx.app.news.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class NewsArticleInfoBo {
    @NotNull(message = "文章ID不能为空")
    private Long id;
}
