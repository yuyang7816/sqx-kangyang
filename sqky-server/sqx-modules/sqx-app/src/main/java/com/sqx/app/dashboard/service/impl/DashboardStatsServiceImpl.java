package com.sqx.app.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.activity.db.service.IActivityRegistrationService;
import com.sqx.app.activity.domain.entity.ActivityRegistration;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.app.communitylife.neighbor.db.service.INeighborPostService;
import com.sqx.app.communitylife.neighbor.domain.entity.NeighborPost;
import com.sqx.app.communitylife.repair.db.service.IRepairOrderService;
import com.sqx.app.communitylife.repair.domain.entity.RepairOrder;
import com.sqx.app.communitylife.volunteer.db.service.IVolunteerApplyService;
import com.sqx.app.consultation.db.service.IConsultationService;
import com.sqx.app.consultation.domain.entity.Consultation;
import com.sqx.app.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.app.dashboard.domain.vo.*;
import com.sqx.app.dashboard.service.DashboardStatsService;
import com.sqx.app.dashboard.support.DashboardRangeHelper;
import com.sqx.app.dashboard.support.DashboardRangeHelper.ResolvedRange;
import com.sqx.app.health.db.service.IAlertEventService;
import com.sqx.app.health.domain.entity.AlertEvent;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.marketing.points.db.service.IPointsExchangeService;
import com.sqx.app.marketing.points.domain.entity.PointsExchange;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenOrderService;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenOrder;
import com.sqx.app.servicefulfillment.service.db.service.IServiceBookingService;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceBooking;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 分模块经营统计：统一时间窗；商城成交额仅商品类订单，不含佣金/上门服务单
 */
@Service
public class DashboardStatsServiceImpl implements DashboardStatsService {

    private static final List<Integer> PAID_ORDER_STATUSES = Arrays.asList(2, 3, 4, 5);
    /** 商城成交额仅计商品类订单，不含食堂/上门服务/问诊，也不含分销佣金 */
    private static final List<String> MALL_MERCHANDISE_TYPES = Arrays.asList("product", "mall", "groupbuy");
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private IUserService iUserService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private ICanteenOrderService iCanteenOrderService;
    @Resource
    private IActivityRegistrationService iActivityRegistrationService;
    @Resource
    private IRepairOrderService iRepairOrderService;
    @Resource
    private INeighborPostService iNeighborPostService;
    @Resource
    private IVolunteerApplyService iVolunteerApplyService;
    @Resource
    private IAlertEventService iAlertEventService;
    @Resource
    private IConsultationService iConsultationService;
    @Resource
    private IServiceBookingService iServiceBookingService;
    @Resource
    private IPointsExchangeService iPointsExchangeService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private ICommunityService iCommunityService;
    @Resource
    private DictEnumService dictEnumService;

    @Override
    public ModuleStatsVo userStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("user", "用户增长", range);

        long newUsers = countInRange(iUserService, "create_time", range);
        long totalUsers = iUserService.count(new QueryWrapper<>());
        vo.getKpis().add(kpi("newUsers", "新增用户", newUsers, "人"));
        vo.getKpis().add(kpi("totalUsers", "累计用户", totalUsers, "人"));

        Map<String, BigDecimal> trend = countTrend(iUserService, "create_time", range);
        vo.setLineChart(lineOf(range.getBuckets(), "新增用户", trend));
        vo.setBarChart(barOf(range.getBuckets(), "新增用户", trend));

        // 饼图：按社区分布（区间内新增）
        QueryWrapper<UserEntity> pieQw = between(new QueryWrapper<>(), "create_time", range);
        pieQw.select("IFNULL(community_id, 0) AS dim", "COUNT(*) AS cnt");
        pieQw.groupBy("IFNULL(community_id, 0)");
        List<Map<String, Object>> pieRows = iUserService.listMaps(pieQw);
        Map<Long, String> communityNames = loadCommunityNames(pieRows);
        PieChartVo pie = new PieChartVo();
        pie.setTitle("新增用户社区分布");
        for (Map<String, Object> row : pieRows) {
            long cid = toLong(row.get("dim"));
            String name = cid <= 0 ? "未绑定社区" : communityNames.getOrDefault(cid, "社区#" + cid);
            pie.getItems().add(new PieChartVo.Item(name, toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<UserEntity> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        List<UserEntity> recent = iUserService.list(listQw);
        Set<Long> listCommunityIds = recent.stream()
                .map(UserEntity::getCommunityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (!listCommunityIds.isEmpty()) {
            for (Community c : iCommunityService.listByIds(listCommunityIds)) {
                communityNames.putIfAbsent(c.getId(), c.getCommunityName());
            }
        }
        for (UserEntity u : recent) {
            Long cid = u.getCommunityId();
            vo.getList().add(new StatListItemVo(
                    maskPhone(u.getPhone(), u.getUserName()),
                    u.getCreateTime() == null ? "" : u.getCreateTime().format(DT),
                    "新注册",
                    cid == null ? "" : communityNames.getOrDefault(cid, "")
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo mallStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("mall", "商城经营", range);

        QueryWrapper<MallOrder> countQw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(countQw);
        long orderCount = iMallOrderService.count(countQw);

        QueryWrapper<MallOrder> paidQw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(paidQw);
        paidQw.in("status", PAID_ORDER_STATUSES);
        long paidCount = iMallOrderService.count(paidQw);

        BigDecimal gmv = sumPaidGmv(range);
        vo.getKpis().add(kpi("orderCount", "下单数", orderCount, "笔"));
        vo.getKpis().add(kpi("paidCount", "已支付", paidCount, "笔"));
        vo.getKpis().add(kpi("gmv", "成交额", gmv, "元"));

        Map<String, BigDecimal> orderTrend = mallOrderCountTrend(range);
        Map<String, BigDecimal> gmvTrend = gmvTrend(range);
        LineChartVo line = new LineChartVo();
        line.setCategories(new ArrayList<>(range.getBuckets()));
        line.getSeries().add(new LineChartVo.Series("下单数", align(range.getBuckets(), orderTrend)));
        line.getSeries().add(new LineChartVo.Series("成交额", align(range.getBuckets(), gmvTrend)));
        vo.setLineChart(line);
        vo.setBarChart(barOf(range.getBuckets(), "下单数", orderTrend));

        QueryWrapper<MallOrder> statusQw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(statusQw);
        statusQw.select("status AS dim", "COUNT(*) AS cnt");
        statusQw.groupBy("status");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("订单状态分布");
        for (Map<String, Object> row : iMallOrderService.listMaps(statusQw)) {
            pie.getItems().add(new PieChartVo.Item(mallStatusLabel(toInt(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<MallOrder> listQw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(listQw);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (MallOrder o : iMallOrderService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    o.getOrderNo(),
                    o.getCreateTime() == null ? "" : o.getCreateTime().format(DT),
                    "¥" + nvl(o.getPayAmount()).setScale(2, RoundingMode.HALF_UP),
                    mallStatusLabel(o.getStatus())
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo canteenStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("canteen", "食堂订餐", range);

        long total = countInRange(iCanteenOrderService, "create_time", range);
        QueryWrapper<CanteenOrder> verifiedQw = between(new QueryWrapper<>(), "create_time", range);
        verifiedQw.eq("voucher_status", 1);
        long verified = iCanteenOrderService.count(verifiedQw);
        vo.getKpis().add(kpi("orderCount", "订餐数", total, "单"));
        vo.getKpis().add(kpi("verified", "已核销", verified, "单"));

        Map<String, BigDecimal> trend = countTrend(iCanteenOrderService, "create_time", range);
        vo.setLineChart(lineOf(range.getBuckets(), "订餐数", trend));

        QueryWrapper<CanteenOrder> fulfillQw = between(new QueryWrapper<>(), "create_time", range);
        fulfillQw.select("IFNULL(fulfill_type,'unknown') AS dim", "COUNT(*) AS cnt");
        fulfillQw.groupBy("IFNULL(fulfill_type,'unknown')");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("履约方式");
        for (Map<String, Object> row : iCanteenOrderService.listMaps(fulfillQw)) {
            pie.getItems().add(new PieChartVo.Item(canteenFulfillLabel(String.valueOf(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<CanteenOrder> mealQw = between(new QueryWrapper<>(), "create_time", range);
        mealQw.select("IFNULL(meal_type,'未知') AS dim", "COUNT(*) AS cnt");
        mealQw.groupBy("IFNULL(meal_type,'未知')");
        List<Map<String, Object>> mealRows = iCanteenOrderService.listMaps(mealQw);
        BarChartVo bar = new BarChartVo();
        List<String> cats = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();
        for (Map<String, Object> row : mealRows) {
            cats.add(mealTypeLabel(String.valueOf(row.get("dim"))));
            data.add(toDecimal(row.get("cnt")));
        }
        bar.setCategories(cats);
        bar.getSeries().add(new BarChartVo.Series("餐次", data));
        vo.setBarChart(bar);

        QueryWrapper<CanteenOrder> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (CanteenOrder o : iCanteenOrderService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    o.getOrderNo(),
                    o.getDishSummary(),
                    Objects.equals(o.getVoucherStatus(), 1) ? "已核销" : "未核销",
                    o.getCreateTime() == null ? "" : o.getCreateTime().format(DT)
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo activityStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("activity", "社区活动", range);

        QueryWrapper<ActivityRegistration> activeQw = between(new QueryWrapper<>(), "create_time", range);
        activeQw.eq("status", 1);
        long ok = iActivityRegistrationService.count(activeQw);
        QueryWrapper<ActivityRegistration> cancelQw = between(new QueryWrapper<>(), "create_time", range);
        cancelQw.eq("status", 2);
        long cancel = iActivityRegistrationService.count(cancelQw);
        vo.getKpis().add(kpi("registrations", "有效报名", ok, "人次"));
        vo.getKpis().add(kpi("cancelled", "已取消", cancel, "人次"));

        Map<String, BigDecimal> trend = countTrend(iActivityRegistrationService, "create_time", range);
        vo.setLineChart(lineOf(range.getBuckets(), "报名数", trend));
        vo.setBarChart(barOf(range.getBuckets(), "报名数", trend));

        QueryWrapper<ActivityRegistration> pieQw = between(new QueryWrapper<>(), "create_time", range);
        pieQw.select("status AS dim", "COUNT(*) AS cnt");
        pieQw.groupBy("status");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("报名状态");
        for (Map<String, Object> row : iActivityRegistrationService.listMaps(pieQw)) {
            int st = toInt(row.get("dim"));
            pie.getItems().add(new PieChartVo.Item(st == 2 ? "已取消" : "已报名", toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<ActivityRegistration> topQw = between(new QueryWrapper<>(), "create_time", range);
        topQw.select("IFNULL(activity_code,'-') AS dim", "COUNT(*) AS cnt");
        topQw.eq("status", 1);
        topQw.groupBy("IFNULL(activity_code,'-')");
        topQw.orderByDesc("cnt").last("LIMIT 10");
        for (Map<String, Object> row : iActivityRegistrationService.listMaps(topQw)) {
            vo.getList().add(new StatListItemVo(
                    String.valueOf(row.get("dim")),
                    "活动报名",
                    toDecimal(row.get("cnt")).toPlainString() + " 人",
                    ""
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo communityStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("community", "社区治理", range);

        long repair = countInRange(iRepairOrderService, "create_time", range);
        long neighbor = countInRange(iNeighborPostService, "create_time", range);
        long volunteer = countInRange(iVolunteerApplyService, "create_time", range);
        vo.getKpis().add(kpi("repair", "报修工单", repair, "单"));
        vo.getKpis().add(kpi("neighbor", "邻里帖子", neighbor, "条"));
        vo.getKpis().add(kpi("volunteer", "志愿报名", volunteer, "人次"));

        Map<String, BigDecimal> repairTrend = countTrend(iRepairOrderService, "create_time", range);
        Map<String, BigDecimal> neighborTrend = countTrend(iNeighborPostService, "create_time", range);
        LineChartVo line = new LineChartVo();
        line.setCategories(new ArrayList<>(range.getBuckets()));
        line.getSeries().add(new LineChartVo.Series("报修", align(range.getBuckets(), repairTrend)));
        line.getSeries().add(new LineChartVo.Series("邻里", align(range.getBuckets(), neighborTrend)));
        vo.setLineChart(line);

        QueryWrapper<RepairOrder> statusQw = between(new QueryWrapper<>(), "create_time", range);
        statusQw.select("status AS dim", "COUNT(*) AS cnt");
        statusQw.groupBy("status");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("报修状态");
        for (Map<String, Object> row : iRepairOrderService.listMaps(statusQw)) {
            pie.getItems().add(new PieChartVo.Item(repairStatusLabel(toInt(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<RepairOrder> typeQw = between(new QueryWrapper<>(), "create_time", range);
        typeQw.select("IFNULL(repair_type,'其他') AS dim", "COUNT(*) AS cnt");
        typeQw.groupBy("IFNULL(repair_type,'其他')");
        typeQw.orderByDesc("cnt").last("LIMIT 8");
        List<Map<String, Object>> typeRows = iRepairOrderService.listMaps(typeQw);
        BarChartVo bar = new BarChartVo();
        List<String> cats = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();
        for (Map<String, Object> row : typeRows) {
            cats.add(repairTypeLabel(String.valueOf(row.get("dim"))));
            data.add(toDecimal(row.get("cnt")));
        }
        bar.setCategories(cats);
        bar.getSeries().add(new BarChartVo.Series("报修类型", data));
        vo.setBarChart(bar);

        QueryWrapper<RepairOrder> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (RepairOrder o : iRepairOrderService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    o.getOrderNo(),
                    repairTypeLabel(o.getRepairType()) + " · " + nullToEmpty(o.getLocation()),
                    repairStatusLabel(o.getStatus()),
                    o.getCreateTime() == null ? "" : o.getCreateTime().format(DT)
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo healthStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("health", "健康预警", range);

        long total = countInRange(iAlertEventService, "create_time", range);
        QueryWrapper<AlertEvent> unreadQw = between(new QueryWrapper<>(), "create_time", range);
        unreadQw.eq("read_status", 0);
        long unread = iAlertEventService.count(unreadQw);
        vo.getKpis().add(kpi("alerts", "预警数", total, "条"));
        vo.getKpis().add(kpi("unread", "未读", unread, "条"));

        Map<String, BigDecimal> trend = countTrend(iAlertEventService, "create_time", range);
        vo.setLineChart(lineOf(range.getBuckets(), "预警数", trend));
        vo.setBarChart(barOf(range.getBuckets(), "预警数", trend));

        QueryWrapper<AlertEvent> metricQw = between(new QueryWrapper<>(), "create_time", range);
        metricQw.select("IFNULL(metric_type,'其他') AS dim", "COUNT(*) AS cnt");
        metricQw.groupBy("IFNULL(metric_type,'其他')");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("指标类型");
        for (Map<String, Object> row : iAlertEventService.listMaps(metricQw)) {
            pie.getItems().add(new PieChartVo.Item(healthMetricLabel(String.valueOf(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<AlertEvent> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (AlertEvent e : iAlertEventService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    e.getEventCode(),
                    e.getMessage(),
                    Objects.equals(e.getReadStatus(), 1) ? "已读" : "未读",
                    e.getCreateTime() == null ? "" : e.getCreateTime().format(DT)
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo consultationStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("consultation", "问诊服务", range);

        long total = countInRange(iConsultationService, "create_time", range);
        vo.getKpis().add(kpi("consults", "问诊数", total, "单"));

        Map<String, BigDecimal> trend = countTrend(iConsultationService, "create_time", range);
        vo.setLineChart(lineOf(range.getBuckets(), "问诊数", trend));

        QueryWrapper<Consultation> statusQw = between(new QueryWrapper<>(), "create_time", range);
        statusQw.select("status AS dim", "COUNT(*) AS cnt");
        statusQw.groupBy("status");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("问诊状态");
        for (Map<String, Object> row : iConsultationService.listMaps(statusQw)) {
            pie.getItems().add(new PieChartVo.Item(consultStatusLabel(toInt(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<Consultation> riskQw = between(new QueryWrapper<>(), "create_time", range);
        riskQw.select("IFNULL(risk_level,'unknown') AS dim", "COUNT(*) AS cnt");
        riskQw.groupBy("IFNULL(risk_level,'unknown')");
        List<Map<String, Object>> riskRows = iConsultationService.listMaps(riskQw);
        BarChartVo bar = new BarChartVo();
        List<String> cats = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();
        for (Map<String, Object> row : riskRows) {
            cats.add(riskLabel(String.valueOf(row.get("dim"))));
            data.add(toDecimal(row.get("cnt")));
        }
        bar.setCategories(cats);
        bar.getSeries().add(new BarChartVo.Series("风险等级", data));
        vo.setBarChart(bar);

        QueryWrapper<Consultation> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (Consultation c : iConsultationService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    c.getConsultCode(),
                    c.getSymptomSummary() != null ? c.getSymptomSummary() : c.getDescription(),
                    consultStatusLabel(c.getStatus()),
                    c.getCreateTime() == null ? "" : c.getCreateTime().format(DT)
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo serviceStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("service", "上门服务", range);

        long total = countInRange(iServiceBookingService, "create_time", range);
        QueryWrapper<ServiceBooking> doneQw = between(new QueryWrapper<>(), "create_time", range);
        doneQw.eq("status", 4);
        long done = iServiceBookingService.count(doneQw);
        vo.getKpis().add(kpi("bookings", "预约数", total, "单"));
        vo.getKpis().add(kpi("completed", "已完成", done, "单"));

        Map<String, BigDecimal> trend = countTrend(iServiceBookingService, "create_time", range);
        vo.setLineChart(lineOf(range.getBuckets(), "预约数", trend));
        vo.setBarChart(barOf(range.getBuckets(), "预约数", trend));

        QueryWrapper<ServiceBooking> statusQw = between(new QueryWrapper<>(), "create_time", range);
        statusQw.select("status AS dim", "COUNT(*) AS cnt");
        statusQw.groupBy("status");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("预约状态");
        for (Map<String, Object> row : iServiceBookingService.listMaps(statusQw)) {
            pie.getItems().add(new PieChartVo.Item(serviceStatusLabel(toInt(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<ServiceBooking> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (ServiceBooking b : iServiceBookingService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    b.getBookingNo(),
                    b.getServiceName(),
                    serviceStatusLabel(b.getStatus()),
                    b.getCreateTime() == null ? "" : b.getCreateTime().format(DT)
            ));
        }
        return vo;
    }

    @Override
    public ModuleStatsVo marketingStats(DashboardRangeBo bo) {
        ResolvedRange range = DashboardRangeHelper.resolve(bo);
        ModuleStatsVo vo = baseVo("marketing", "营销分销", range);

        long exchanges = countInRange(iPointsExchangeService, "create_time", range);
        QueryWrapper<ReferralCommission> incomeQw = between(new QueryWrapper<>(), "create_time", range);
        incomeQw.eq("direction", 1);
        incomeQw.in("type", Arrays.asList(1, 2));
        long commissionCnt = iReferralCommissionService.count(incomeQw);
        BigDecimal commissionAmount = sumCommission(range);
        long withdrawCnt = countInRange(iWithdrawRecordService, "create_time", range);

        vo.getKpis().add(kpi("exchanges", "积分兑换", exchanges, "单"));
        vo.getKpis().add(kpi("commissionCount", "佣金笔数", commissionCnt, "笔"));
        vo.getKpis().add(kpi("commissionAmount", "佣金金额", commissionAmount, "元"));
        vo.getKpis().add(kpi("withdraws", "提现申请", withdrawCnt, "笔"));

        Map<String, BigDecimal> commissionTrend = commissionTrend(range);
        Map<String, BigDecimal> exchangeTrend = countTrend(iPointsExchangeService, "create_time", range);
        LineChartVo line = new LineChartVo();
        line.setCategories(new ArrayList<>(range.getBuckets()));
        line.getSeries().add(new LineChartVo.Series("佣金金额", align(range.getBuckets(), commissionTrend)));
        line.getSeries().add(new LineChartVo.Series("积分兑换", align(range.getBuckets(), exchangeTrend)));
        vo.setLineChart(line);

        QueryWrapper<PointsExchange> statusQw = between(new QueryWrapper<>(), "create_time", range);
        statusQw.select("IFNULL(status,'unknown') AS dim", "COUNT(*) AS cnt");
        statusQw.groupBy("IFNULL(status,'unknown')");
        PieChartVo pie = new PieChartVo();
        pie.setTitle("积分兑换状态");
        for (Map<String, Object> row : iPointsExchangeService.listMaps(statusQw)) {
            pie.getItems().add(new PieChartVo.Item(pointsStatusLabel(String.valueOf(row.get("dim"))), toDecimal(row.get("cnt"))));
        }
        vo.setPieChart(pie);

        QueryWrapper<WithdrawRecord> wStatusQw = between(new QueryWrapper<>(), "create_time", range);
        wStatusQw.select("status AS dim", "COUNT(*) AS cnt");
        wStatusQw.groupBy("status");
        List<Map<String, Object>> wRows = iWithdrawRecordService.listMaps(wStatusQw);
        BarChartVo bar = new BarChartVo();
        List<String> cats = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();
        for (Map<String, Object> row : wRows) {
            cats.add(withdrawStatusLabel(toInt(row.get("dim"))));
            data.add(toDecimal(row.get("cnt")));
        }
        bar.setCategories(cats);
        bar.getSeries().add(new BarChartVo.Series("提现状态", data));
        vo.setBarChart(bar);

        QueryWrapper<WithdrawRecord> listQw = between(new QueryWrapper<>(), "create_time", range);
        listQw.orderByDesc("create_time").last("LIMIT 10");
        for (WithdrawRecord w : iWithdrawRecordService.list(listQw)) {
            vo.getList().add(new StatListItemVo(
                    "提现 #" + w.getId(),
                    "用户 " + w.getUserId(),
                    "¥" + nvl(w.getAmount()).setScale(2, RoundingMode.HALF_UP),
                    withdrawStatusLabel(w.getStatus())
            ));
        }
        return vo;
    }

    // ---------- helpers ----------

    private ModuleStatsVo baseVo(String module, String name, ResolvedRange range) {
        ModuleStatsVo vo = new ModuleStatsVo();
        vo.setModule(module);
        vo.setModuleName(name);
        vo.setRangeType(range.getRangeType());
        vo.setStartTime(range.getStartInclusive().format(DT));
        vo.setEndTime(range.getEndExclusive().format(DT));
        return vo;
    }

    private StatKpiVo kpi(String key, String label, long value, String unit) {
        return new StatKpiVo(key, label, BigDecimal.valueOf(value), unit);
    }

    private StatKpiVo kpi(String key, String label, BigDecimal value, String unit) {
        return new StatKpiVo(key, label, nvl(value), unit);
    }

    private <T> QueryWrapper<T> between(QueryWrapper<T> qw, String column, ResolvedRange range) {
        qw.ge(column, range.getStartInclusive());
        qw.lt(column, range.getEndExclusive());
        return qw;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private long countInRange(com.baomidou.mybatisplus.extension.service.IService service, String column, ResolvedRange range) {
        QueryWrapper qw = between(new QueryWrapper<>(), column, range);
        return service.count(qw);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Map<String, BigDecimal> countTrend(com.baomidou.mybatisplus.extension.service.IService service,
                                               String column, ResolvedRange range) {
        QueryWrapper qw = between(new QueryWrapper<>(), column, range);
        String bucketExpr = range.sqlBucketExpr(column);
        qw.select(bucketExpr + " AS bucket", "COUNT(*) AS cnt");
        qw.groupBy(bucketExpr);
        qw.orderByAsc("bucket");
        List<Map<String, Object>> rows = service.listMaps(qw);
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            if (row.get("bucket") != null) {
                map.put(String.valueOf(row.get("bucket")), toDecimal(row.get("cnt")));
            }
        }
        return map;
    }

    private BigDecimal sumPaidGmv(ResolvedRange range) {
        QueryWrapper<MallOrder> qw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(qw);
        qw.select("COALESCE(SUM(pay_amount),0) AS gmv");
        qw.in("status", PAID_ORDER_STATUSES);
        Map<String, Object> row = iMallOrderService.getMap(qw);
        return row == null ? BigDecimal.ZERO : toDecimal(row.get("gmv"));
    }

    private Map<String, BigDecimal> gmvTrend(ResolvedRange range) {
        QueryWrapper<MallOrder> qw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(qw);
        String bucketExpr = range.sqlBucketExpr("create_time");
        qw.select(bucketExpr + " AS bucket", "COALESCE(SUM(pay_amount),0) AS gmv");
        qw.in("status", PAID_ORDER_STATUSES);
        qw.groupBy(bucketExpr);
        qw.orderByAsc("bucket");
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Map<String, Object> row : iMallOrderService.listMaps(qw)) {
            if (row.get("bucket") != null) {
                map.put(String.valueOf(row.get("bucket")), toDecimal(row.get("gmv")));
            }
        }
        return map;
    }

    private Map<String, BigDecimal> mallOrderCountTrend(ResolvedRange range) {
        QueryWrapper<MallOrder> qw = between(new QueryWrapper<>(), "create_time", range);
        applyMallMerchandiseFilter(qw);
        String bucketExpr = range.sqlBucketExpr("create_time");
        qw.select(bucketExpr + " AS bucket", "COUNT(*) AS cnt");
        qw.groupBy(bucketExpr);
        qw.orderByAsc("bucket");
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Map<String, Object> row : iMallOrderService.listMaps(qw)) {
            if (row.get("bucket") != null) {
                map.put(String.valueOf(row.get("bucket")), toDecimal(row.get("cnt")));
            }
        }
        return map;
    }

    /** 仅商品/拼团类商城订单；空类型按历史物理商品单兼容 */
    private void applyMallMerchandiseFilter(QueryWrapper<MallOrder> qw) {
        qw.and(w -> w.in("order_type", MALL_MERCHANDISE_TYPES)
                .or().isNull("order_type")
                .or().eq("order_type", ""));
    }

    private BigDecimal sumCommission(ResolvedRange range) {
        QueryWrapper<ReferralCommission> qw = between(new QueryWrapper<>(), "create_time", range);
        qw.select("COALESCE(SUM(amount),0) AS amt");
        qw.eq("direction", 1);
        qw.in("type", Arrays.asList(1, 2));
        Map<String, Object> row = iReferralCommissionService.getMap(qw);
        return row == null ? BigDecimal.ZERO : toDecimal(row.get("amt"));
    }

    private Map<String, BigDecimal> commissionTrend(ResolvedRange range) {
        QueryWrapper<ReferralCommission> qw = between(new QueryWrapper<>(), "create_time", range);
        String bucketExpr = range.sqlBucketExpr("create_time");
        qw.select(bucketExpr + " AS bucket", "COALESCE(SUM(amount),0) AS amt");
        qw.eq("direction", 1);
        qw.in("type", Arrays.asList(1, 2));
        qw.groupBy(bucketExpr);
        qw.orderByAsc("bucket");
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Map<String, Object> row : iReferralCommissionService.listMaps(qw)) {
            if (row.get("bucket") != null) {
                map.put(String.valueOf(row.get("bucket")), toDecimal(row.get("amt")));
            }
        }
        return map;
    }

    private LineChartVo lineOf(List<String> buckets, String name, Map<String, BigDecimal> trend) {
        LineChartVo line = new LineChartVo();
        line.setCategories(new ArrayList<>(buckets));
        line.getSeries().add(new LineChartVo.Series(name, align(buckets, trend)));
        return line;
    }

    private BarChartVo barOf(List<String> buckets, String name, Map<String, BigDecimal> trend) {
        BarChartVo bar = new BarChartVo();
        bar.setCategories(new ArrayList<>(buckets));
        bar.getSeries().add(new BarChartVo.Series(name, align(buckets, trend)));
        return bar;
    }

    private List<BigDecimal> align(List<String> buckets, Map<String, BigDecimal> trend) {
        List<BigDecimal> data = new ArrayList<>(buckets.size());
        for (String b : buckets) {
            data.add(trend.getOrDefault(b, BigDecimal.ZERO));
        }
        return data;
    }

    private Map<Long, String> loadCommunityNames(List<Map<String, Object>> pieRows) {
        Set<Long> ids = pieRows.stream()
                .map(r -> toLong(r.get("dim")))
                .filter(id -> id > 0)
                .collect(Collectors.toSet());
        Map<Long, String> map = new HashMap<>();
        if (ids.isEmpty()) return map;
        List<Community> list = iCommunityService.listByIds(ids);
        for (Community c : list) {
            map.put(c.getId(), c.getCommunityName());
        }
        return map;
    }

    private static BigDecimal nvl(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private static BigDecimal toDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal) return (BigDecimal) v;
        if (v instanceof Number) return BigDecimal.valueOf(((Number) v).doubleValue());
        try {
            return new BigDecimal(String.valueOf(v));
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private static long toLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        try {
            return Long.parseLong(String.valueOf(v));
        } catch (Exception e) {
            return 0L;
        }
    }

    private static int toInt(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).intValue();
        try {
            return Integer.parseInt(String.valueOf(v));
        } catch (Exception e) {
            return 0;
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String maskPhone(String phone, String fallback) {
        if (phone != null && phone.length() >= 7) {
            return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
        }
        return fallback != null ? fallback : "--";
    }

    private static String mallStatusLabel(Integer s) {
        if (s == null) return "未知";
        switch (s) {
            case 0: return "已取消";
            case 1: return "待付款";
            case 2: return "待发货";
            case 3: return "待收货";
            case 4: return "已完成";
            case 5: return "待使用";
            default: return "状态" + s;
        }
    }

    private static String canteenFulfillLabel(String t) {
        if (t == null || "unknown".equals(t) || "null".equals(t)) return "未知";
        if ("pickup".equals(t)) return "到店取餐";
        if ("delivery".equals(t)) return "送餐上门";
        return t;
    }

    private String mealTypeLabel(String code) {
        if (code == null || "未知".equals(code) || "null".equals(code)) return "未知";
        return dictEnumService.labelOf(DictEnumService.TYPE_MEAL, code);
    }

    private String repairTypeLabel(String code) {
        if (code == null || code.trim().isEmpty() || "null".equals(code)) return "其他";
        return dictEnumService.labelOf(DictEnumService.TYPE_REPAIR, code);
    }

    private static String healthMetricLabel(String code) {
        if (code == null || "其他".equals(code) || "null".equals(code)) return "其他";
        switch (code) {
            case "blood_pressure": return "血压";
            case "heart_rate": return "心率";
            case "blood_sugar": return "血糖";
            case "blood_oxygen": return "血氧";
            case "temperature": return "体温";
            case "steps": return "步数";
            case "sleep": return "睡眠";
            default: return code;
        }
    }

    private static String repairStatusLabel(Integer s) {
        if (s == null) return "未知";
        switch (s) {
            case 1: return "待处理";
            case 2: return "处理中";
            case 3: return "已完成";
            default: return "状态" + s;
        }
    }

    private static String consultStatusLabel(Integer s) {
        if (s == null) return "未知";
        switch (s) {
            case 1: return "分析中";
            case 2: return "已诊断";
            case 3: return "已预约";
            case 4: return "已完成";
            default: return "状态" + s;
        }
    }

    private static String riskLabel(String r) {
        if ("low".equals(r)) return "低风险";
        if ("medium".equals(r)) return "中风险";
        if ("high".equals(r)) return "高风险";
        return "未标注";
    }

    private static String serviceStatusLabel(Integer s) {
        if (s == null) return "未知";
        switch (s) {
            case 0: return "已取消";
            case 1: return "待支付";
            case 2: return "待派单";
            case 3: return "已派单";
            case 5: return "服务中";
            case 4: return "已完成";
            default: return "状态" + s;
        }
    }

    private static String pointsStatusLabel(String s) {
        if ("pending".equals(s)) return "待自提";
        if ("done".equals(s)) return "已完成";
        if ("expired".equals(s)) return "已过期";
        if (s == null || "unknown".equals(s)) return "未知";
        return s;
    }

    private static String withdrawStatusLabel(Integer s) {
        if (s == null) return "未知";
        switch (s) {
            case 1: return "处理中";
            case 2: return "成功";
            case 3: return "已拒绝";
            default: return "状态" + s;
        }
    }
}
