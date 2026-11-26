package com.sqx.app.communitylife.neighbor.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 邻里信息审核 */
@Data
public class NeighborAuditBo {

    @NotBlank(message = "帖子编码不能为空")
    @Schema(description = "帖子编码")
    private String postCode;

    @NotNull(message = "审核状态不能为空")
    @Schema(description = "审核状态：1通过 2驳回")
    private Integer auditStatus;

    @Schema(description = "审核备注/驳回原因")
    private String auditRemark;
}
