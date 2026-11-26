package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 趋势点 */
@Data
public class HealthTrendPointVo {

    @Schema(description = "日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "数值/收缩压")
    private BigDecimal value;

    @Schema(description = "舒张压")
    private Integer diastolic;
}
