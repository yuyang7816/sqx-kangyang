package com.sqx.app.facade.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** UniApp 分销信息 VO */
@Data
public class DistributionInfoVo {

    @Schema(description = "可提现佣金")
    private BigDecimal withdrawable;

    @Schema(description = "累计推广人数")
    private Long inviteCount;

    @Schema(description = "累计总佣金")
    private BigDecimal totalCommission;

    @Schema(description = "分销规则说明（运营配置，来自 sys_config）")
    private List<String> rules;
}
