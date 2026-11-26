package com.sqx.app.news.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
public class NewsArticleVo {

    private Long id;
    private String articleCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    private Long categoryId;
    private String categoryName;
    private String title;
    private String summary;
    private String cover;
    private String content;
    private Integer views;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishDate;

    private Integer status;

    @Schema(description = "是否推荐：0否 1是")
    private Integer isRecommend;

    private Integer sort;
}
