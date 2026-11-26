package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** UniApp 团队成员 VO */
@Data
public class DistributionTeamMemberVo {

    @Schema(description = "编号（页内序号）")
    private Long index;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "加入时间")
    private String joinTime;
}
