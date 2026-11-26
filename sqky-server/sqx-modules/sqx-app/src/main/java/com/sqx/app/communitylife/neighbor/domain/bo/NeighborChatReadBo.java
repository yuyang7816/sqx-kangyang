package com.sqx.app.communitylife.neighbor.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 标记邻里会话已读 */
@Data
public class NeighborChatReadBo {

    @NotBlank(message = "帖子编码不能为空")
    @Schema(description = "帖子编码")
    private String postCode;

    @NotNull(message = "对方用户不能为空")
    @Schema(description = "对方用户ID")
    private Long peerUserId;
}
