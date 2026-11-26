package com.sqx.app.communitylife.neighbor.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/** 管理端查看某一会话的全部聊天消息 */
@Data
public class NeighborChatSessionDetailBo {

    @NotBlank
    @Schema(description = "帖子编码")
    private String postCode;

    @NotNull
    @Schema(description = "会话用户A")
    private Long userIdA;

    @NotNull
    @Schema(description = "会话用户B")
    private Long userIdB;
}
