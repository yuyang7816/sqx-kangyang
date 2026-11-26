package com.sqx.app.dashboard.controller;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.app.dashboard.domain.vo.DashboardMetricsVo;
import com.sqx.app.dashboard.domain.vo.ModuleStatsVo;
import com.sqx.app.dashboard.service.DashboardMetricsService;
import com.sqx.app.dashboard.service.DashboardStatsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-工作台统计", description = "Dashboard 业务指标与分模块经营分析")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/dashboard")
public class AdminDashboardController {

    @Resource
    private DashboardMetricsService dashboardMetricsService;
    @Resource
    private DashboardStatsService dashboardStatsService;

    @Operation(summary = "业务指标汇总（全量口径，兼容旧工作台）")
    @PostMapping("metrics")
    public Result<DashboardMetricsVo> metrics() {
        return Result.success(dashboardMetricsService.metrics());
    }

    @Operation(summary = "用户增长统计")
    @PostMapping("stats/user")
    public Result<ModuleStatsVo> userStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.userStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "商城经营统计")
    @PostMapping("stats/mall")
    public Result<ModuleStatsVo> mallStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.mallStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "食堂订餐统计")
    @PostMapping("stats/canteen")
    public Result<ModuleStatsVo> canteenStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.canteenStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "社区活动统计")
    @PostMapping("stats/activity")
    public Result<ModuleStatsVo> activityStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.activityStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "社区治理统计（报修/邻里/志愿）")
    @PostMapping("stats/community")
    public Result<ModuleStatsVo> communityStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.communityStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "健康预警统计")
    @PostMapping("stats/health")
    public Result<ModuleStatsVo> healthStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.healthStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "问诊服务统计")
    @PostMapping("stats/consultation")
    public Result<ModuleStatsVo> consultationStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.consultationStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "上门服务统计")
    @PostMapping("stats/service")
    public Result<ModuleStatsVo> serviceStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.serviceStats(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "营销分销统计")
    @PostMapping("stats/marketing")
    public Result<ModuleStatsVo> marketingStats(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(dashboardStatsService.marketingStats(bo == null ? new DashboardRangeBo() : bo));
    }
}
