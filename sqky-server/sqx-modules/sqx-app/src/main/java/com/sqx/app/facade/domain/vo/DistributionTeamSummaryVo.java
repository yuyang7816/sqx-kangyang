package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** UniApp 团队数据概览 VO */
@Data
public class DistributionTeamSummaryVo {

    @Schema(description = "邀请好友总数（一级+二级）")
    private Long inviteCount;

    @Schema(description = "一级人数")
    private Long level1Count;

    @Schema(description = "二级人数")
    private Long level2Count;

    @Schema(description = "我的收益（累计）")
    private BigDecimal totalEarnings;

    @Schema(description = "一级返佣比例文案，如 10%")
    private String level1RateText;

    @Schema(description = "二级返佣比例文案，如 5%")
    private String level2RateText;

    @Schema(description = "返佣说明行")
    private List<String> rebateTips;
}
