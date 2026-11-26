package com.sqx.app.communitylife.job.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 岗位分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class JobPostingPageBo extends PageParam {

    @Schema(description = "岗位编码")
    private String jobCode;

    @Schema(description = "岗位名称")
    private String title;

    @Schema(description = "岗位分类")
    private String category;

    @Schema(description = "公司名称")
    private String companyName;

    @Schema(description = "招聘状态")
    private Integer status;

    @Schema(description = "上架状态")
    private Integer state;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;
}
