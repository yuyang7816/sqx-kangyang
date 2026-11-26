package com.sqx.app.health.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 预警事件分页查询 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AlertEventPageBo extends PageParam {

    @Schema(description = "事件编码")
    private String eventCode;

    @Schema(description = "指标类型")
    private String metricType;

    @Schema(description = "用户手机号")
    private String userPhone;
}
