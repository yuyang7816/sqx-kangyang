package com.sqx.app.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 单业务模块统计统一出参（折线 / 饼 / 柱 / 列表）
 */
@Data
@Schema(description = "模块统计结果")
public class ModuleStatsVo {

    @Schema(description = "模块标识")
    private String module;

    @Schema(description = "模块名称")
    private String moduleName;

    @Schema(description = "实际使用的范围类型")
    private String rangeType;

    @Schema(description = "区间开始（含）")
    private String startTime;

    @Schema(description = "区间结束（不含）")
    private String endTime;

    private List<StatKpiVo> kpis = new ArrayList<>();
    private LineChartVo lineChart = new LineChartVo();
    private PieChartVo pieChart = new PieChartVo();
    private BarChartVo barChart = new BarChartVo();
    private List<StatListItemVo> list = new ArrayList<>();
}
