package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 健康数据列表出参 */
@Data
public class HealthDataVo {

    @Schema(description = "趋势数据")
    private List<HealthTrendPointVo> trend;

    @Schema(description = "记录列表")
    private List<HealthRecordVo> records;

    @Schema(description = "指标阈值（来自 sys_config 分项：health_threshold_*）")
    private Object thresholds;
}
