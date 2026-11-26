package com.sqx.app.homeaggregation.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 全局搜索结果项
 */
@Data
public class SearchResultVo {

    @Schema(description = "结果ID")
    private Long id;

    @Schema(description = "类型：activity/volunteer/news/help/dish")
    private String type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "封面")
    private String cover;
}
