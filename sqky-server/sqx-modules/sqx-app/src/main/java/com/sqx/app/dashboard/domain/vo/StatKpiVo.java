package com.sqx.app.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统计 KPI 卡片")
public class StatKpiVo {
    private String key;
    private String label;
    private BigDecimal value;
    private String unit;
}
