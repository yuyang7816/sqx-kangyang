package com.sqx.app.news.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class NewsArticlePageBo extends PageParam {

    @Schema(description = "文章编码")
    private String articleCode;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "是否推荐：0否 1是")
    private Integer isRecommend;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;
}
