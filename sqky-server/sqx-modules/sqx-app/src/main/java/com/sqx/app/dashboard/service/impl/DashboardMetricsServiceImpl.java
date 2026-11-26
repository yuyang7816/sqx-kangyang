package com.sqx.app.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.activity.db.service.IActivityRegistrationService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.dashboard.domain.vo.DashboardMetricsVo;
import com.sqx.app.dashboard.service.DashboardMetricsService;
import com.sqx.app.health.db.service.IAlertEventService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Dashboard 业务指标：汇总与 admin 明细列表同源，禁止跨类混计（如钱包流水不计入 GMV）
 */
@Service
public class DashboardMetricsServiceImpl implements DashboardMetricsService {

    /** 已支付订单状态：待发货/待收货/已完成/待使用（不含已取消0、待付款1） */
    private static final List<Integer> PAID_ORDER_STATUSES = Arrays.asList(2, 3, 4, 5);

    @Resource
    private IUserService iUserService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IActivityRegistrationService iActivityRegistrationService;
    @Resource
    private IAlertEventService iAlertEventService;

    @Override
    public DashboardMetricsVo metrics() {
        DashboardMetricsVo vo = new DashboardMetricsVo();
        vo.setRegisteredUserCount(countRegisteredUsers());
        vo.setOrderGmv(sumOrderGmv());
        vo.setActivityRegistrationCount(countActivityRegistrations());
        vo.setHealthAlertCount(countHealthAlerts());
        return vo;
    }

    /** 与 AdminUserController.list 无筛选项分页 total 同源：tb_user 全表计数 */
    long countRegisteredUsers() {
        return iUserService.count(new QueryWrapper<>());
    }

    /** mall_order 商品类已支付实付合计；不含食堂/上门/问诊履约单，不含钱包流水与分销佣金 */
    BigDecimal sumOrderGmv() {
        QueryWrapper<MallOrder> qw = new QueryWrapper<>();
        qw.select("COALESCE(SUM(pay_amount), 0) AS gmv");
        qw.in("status", PAID_ORDER_STATUSES);
        qw.and(w -> w.in("order_type", Arrays.asList("product", "mall", "groupbuy"))
                .or().isNull("order_type")
                .or().eq("order_type", ""));
        Map<String, Object> row = iMallOrderService.getMap(qw);
        if (row == null || row.get("gmv") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(row.get("gmv").toString());
    }

    /** 与 activity registrations 无筛选项分页 total 同源 */
    long countActivityRegistrations() {
        return iActivityRegistrationService.count(new QueryWrapper<>());
    }

    /** 与 alertEvent/page 无筛选项分页 total 同源 */
    long countHealthAlerts() {
        return iAlertEventService.count(new QueryWrapper<>());
    }
}
