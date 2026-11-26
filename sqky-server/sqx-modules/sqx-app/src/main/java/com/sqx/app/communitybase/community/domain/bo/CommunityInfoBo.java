package com.sqx.app.communitybase.community.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 社区详情/删除
 */
@Data
public class CommunityInfoBo {

    @Schema(description = "社区ID")
    @NotNull(message = "社区ID不能为空")
    private Long id;
}
