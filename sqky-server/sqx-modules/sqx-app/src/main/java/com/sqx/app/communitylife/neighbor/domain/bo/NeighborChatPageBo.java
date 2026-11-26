package com.sqx.app.communitylife.neighbor.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 管理端邻里聊天消息分页 */
@EqualsAndHashCode(callSuper = true)
@Data
public class NeighborChatPageBo extends PageParam {

    @Schema(description = "帖子编码")
    private String postCode;

    @Schema(description = "发送者手机号")
    private String senderPhone;

    @Schema(description = "内容关键字")
    private String keyword;
}
