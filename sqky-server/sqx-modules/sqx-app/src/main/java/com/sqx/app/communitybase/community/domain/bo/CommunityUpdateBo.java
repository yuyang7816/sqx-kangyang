package com.sqx.app.communitybase.community.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 社区更新
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommunityUpdateBo extends CommunitySaveBo {

    @Schema(description = "社区ID")
    @NotNull(message = "社区ID不能为空")
    private Long id;
}
