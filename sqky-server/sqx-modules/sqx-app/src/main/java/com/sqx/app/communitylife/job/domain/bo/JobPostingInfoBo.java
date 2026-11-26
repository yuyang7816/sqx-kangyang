package com.sqx.app.communitylife.job.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 岗位详情/删除 */
@Data
public class JobPostingInfoBo {

    @NotNull(message = "岗位ID不能为空")
    @Schema(description = "岗位ID")
    private Long id;
}
