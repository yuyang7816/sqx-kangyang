package com.sqx.app.health.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 预警规则更新入参 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AlertRuleUpdateBo extends AlertRuleSaveBo {

    @Schema(description = "规则ID")
    private Long id;
}
