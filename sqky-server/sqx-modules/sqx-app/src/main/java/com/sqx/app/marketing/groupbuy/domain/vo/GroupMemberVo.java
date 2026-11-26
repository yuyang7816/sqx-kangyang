package com.sqx.app.marketing.groupbuy.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 拼团成员 VO */
@Data
public class GroupMemberVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "头像")
    private String avatar;
}
