package com.sqx.app.marketing.member.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/** 会员信息 VO（聚合 VIP+等级+积分） */
@Data
public class MemberInfoVo {

    @Schema(description = "成长值")
    private Integer growth;

    @Schema(description = "可用积分")
    private Integer points;

    @Schema(description = "当前等级名称")
    private String levelName;

    @Schema(description = "下一等级名称")
    private String nextLevelName;

    @Schema(description = "下一等级所需成长值")
    private Integer nextGrowth;

    @Schema(description = "是否VIP")
    private Boolean isVip;

    @Schema(description = "VIP到期描述")
    private String vipExpireText;
}
