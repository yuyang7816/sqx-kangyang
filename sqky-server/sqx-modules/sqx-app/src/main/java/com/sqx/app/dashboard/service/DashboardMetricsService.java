package com.sqx.app.dashboard.service;

import com.sqx.app.dashboard.domain.vo.DashboardMetricsVo;

/**
 * 管理端 Dashboard 业务指标（汇总与明细列表同源）
 */
public interface DashboardMetricsService {

    /** 查询四项业务指标，口径与对应 admin 明细页无筛选时分页 total 一致 */
    DashboardMetricsVo metrics();
}
