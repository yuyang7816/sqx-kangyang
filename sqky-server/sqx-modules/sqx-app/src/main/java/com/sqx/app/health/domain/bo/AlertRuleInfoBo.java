package com.sqx.app.health.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/** 预警规则详情查询 */
@Data
public class AlertRuleInfoBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "规则ID")
    private Long id;
}
