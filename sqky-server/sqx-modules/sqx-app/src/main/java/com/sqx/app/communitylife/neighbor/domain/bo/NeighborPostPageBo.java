package com.sqx.app.communitylife.neighbor.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 邻里信息分页查询（管理端） */
@EqualsAndHashCode(callSuper = true)
@Data
public class NeighborPostPageBo extends PageParam {

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型：idle/help/share")
    private String postType;

    @Schema(description = "审核状态：0待审核 1已通过 2已驳回")
    private Integer auditStatus;

    @Schema(description = "发布者手机号")
    private String userPhone;

    @Schema(description = "发布者用户ID")
    private Long userId;

    @Schema(description = "所属社区ID")
    private Long communityId;
}
