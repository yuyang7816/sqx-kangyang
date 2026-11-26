package com.sqx.app.news.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class NewsArticleSaveBo {

    @Schema(description = "文章编码，留空则系统自动生成")
    private String articleCode;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布人用户ID（员工端由服务端写入）")
    private Long publisherUserId;

    @NotNull(message = "分类ID不能为空")
    private Long categoryId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String summary;
    private String cover;
    private String content;
    private LocalDate publishDate;
    private Integer status;

    @Schema(description = "是否推荐：0否 1是")
    private Integer isRecommend;

    private Integer sort;
}
