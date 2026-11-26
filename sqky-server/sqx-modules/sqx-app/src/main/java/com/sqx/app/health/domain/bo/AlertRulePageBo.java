package com.sqx.app.health.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 预警规则分页查询 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AlertRulePageBo extends PageParam {

    @Schema(description = "规则编码")
    private String ruleCode;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "指标类型")
    private String metricType;

    @Schema(description = "状态：1启用 2停用")
    private Integer status;
}
