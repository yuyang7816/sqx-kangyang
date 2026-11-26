package com.sqx.app.help.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class HelpArticlePageBo extends PageParam {

    @Schema(description = "文章编码")
    private String articleCode;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "是否热门")
    private Integer isHot;

    @Schema(description = "状态")
    private Integer status;
}
