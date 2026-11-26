package com.sqx.app.dashboard.service;

import com.sqx.app.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.app.dashboard.domain.vo.ModuleStatsVo;

/**
 * 管理端分模块数据统计
 */
public interface DashboardStatsService {

    ModuleStatsVo userStats(DashboardRangeBo bo);

    ModuleStatsVo mallStats(DashboardRangeBo bo);

    ModuleStatsVo canteenStats(DashboardRangeBo bo);

    ModuleStatsVo activityStats(DashboardRangeBo bo);

    ModuleStatsVo communityStats(DashboardRangeBo bo);

    ModuleStatsVo healthStats(DashboardRangeBo bo);

    ModuleStatsVo consultationStats(DashboardRangeBo bo);

    ModuleStatsVo serviceStats(DashboardRangeBo bo);

    ModuleStatsVo marketingStats(DashboardRangeBo bo);
}
