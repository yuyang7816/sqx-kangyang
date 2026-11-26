package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** UniApp 收益概览 VO */
@Data
public class DistributionEarningsSummaryVo {

    @Schema(description = "总收益")
    private BigDecimal totalEarnings;

    @Schema(description = "一级收益")
    private BigDecimal level1Earnings;

    @Schema(description = "二级收益")
    private BigDecimal level2Earnings;

    @Schema(description = "一级明细条数")
    private Long level1Count;

    @Schema(description = "二级明细条数")
    private Long level2Count;
}
