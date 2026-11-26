package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户绑定社区/楼栋/房间
 */
@Data
public class BindCommunityBO {

    @Schema(description = "社区ID")
    @NotNull(message = "社区不能为空")
    private Long communityId;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "房间ID")
    private Long roomId;
}
