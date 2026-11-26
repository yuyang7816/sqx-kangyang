package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 健康明细出参 */
@Data
public class HealthDetailVo {

    @Schema(description = "趋势")
    private List<HealthTrendPointVo> trend;

    @Schema(description = "记录明细")
    private List<HealthRecordVo> records;
}
