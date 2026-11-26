package com.sqx.app.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端工作台业务指标（与明细列表同源口径）
 */
@Data
@Schema(description = "管理端 Dashboard 业务指标")
public class DashboardMetricsVo {

    @Schema(description = "注册用户数（tb_user 全量，与 /admin/base/user/list 无筛选项 total 一致）")
    private Long registeredUserCount;

    @Schema(description = "商城成交额：商品/拼团已支付订单 pay_amount 合计（status∈2,3,4,5；不含食堂/上门/问诊履约单与分销佣金）")
    private BigDecimal orderGmv;

    @Schema(description = "活动报名数（activity_registration 全量，与报名名单无筛选项 total 一致）")
    private Long activityRegistrationCount;

    @Schema(description = "健康预警数（alert_event 全量，与预警记录无筛选项 total 一致）")
    private Long healthAlertCount;
}
