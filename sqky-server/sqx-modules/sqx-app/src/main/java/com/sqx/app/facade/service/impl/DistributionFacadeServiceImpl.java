package com.sqx.app.facade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.facade.domain.vo.DistributionEarnItemVo;
import com.sqx.app.facade.domain.vo.DistributionEarningsSummaryVo;
import com.sqx.app.facade.domain.vo.DistributionInfoVo;
import com.sqx.app.facade.domain.vo.DistributionOrderVo;
import com.sqx.app.facade.domain.vo.DistributionTeamMemberVo;
import com.sqx.app.facade.domain.vo.DistributionTeamSummaryVo;
import com.sqx.app.facade.service.DistributionFacadeService;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.db.service.IOrderItemService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.domain.entity.OrderItem;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DistributionFacadeServiceImpl implements DistributionFacadeService {

    private static final long PAGE_SIZE = 10L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final BigDecimal DEFAULT_L1_RATE = new BigDecimal("0.10");
    private static final BigDecimal DEFAULT_L2_RATE = new BigDecimal("0.05");

    @Resource
    private IUserService iUserService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public DistributionInfoVo info(Long userId) {
        ReferralUserCommission commission = ensureCommission(userId);
        UserEntity user = iUserService.getById(userId);

        long inviteCount = 0;
        if (user != null && StringUtils.isNotBlank(user.getInvitationCode())) {
            inviteCount = countLevel1(user.getInvitationCode());
        }
        BigDecimal totalCommission = resolveTotalEarnings(user, userId);

        DistributionInfoVo vo = new DistributionInfoVo();
        vo.setWithdrawable(commission.getCommission() == null ? BigDecimal.ZERO : commission.getCommission());
        vo.setInviteCount(inviteCount);
        vo.setTotalCommission(totalCommission);
        vo.setRules(buildDistributionRules());
        return vo;
    }

    /** 分销规则文案：一二级比例 + 管理端 remark */
    private List<String> buildDistributionRules() {
        List<String> rules = new ArrayList<>();
        BigDecimal l1 = resolveConfigRate(ReferralConstant.config.FIRST_COMMISSION, DEFAULT_L1_RATE);
        BigDecimal l2 = resolveConfigRate(ReferralConstant.config.SECOND_COMMISSION, DEFAULT_L2_RATE);
        rules.add("一级好友消费奖励 " + toPercentText(l1));
        rules.add("二级好友消费奖励 " + toPercentText(l2));
        rules.add("商城订单确认收货完成后按实付金额结算佣金。");

        SysConfigEntity config = iSysConfigService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, ReferralConstant.config.FIRST_COMMISSION)
                .last("LIMIT 1"));
        if (config != null && StringUtils.isNotBlank(config.getRemark())) {
            for (String line : config.getRemark().split("\\r?\\n")) {
                if (StringUtils.isNotBlank(line) && !line.contains("一级分佣比例")) {
                    rules.add(line.trim());
                }
            }
        }
        return rules;
    }

    private BigDecimal resolveTotalEarnings(UserEntity user, Long userId) {
        if (user != null && user.getInviteMoney() != null) {
            return user.getInviteMoney();
        }
        BigDecimal total = iReferralCommissionService.sumUserCommission(userId);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    public AppPageVo<DistributionOrderVo> orders(Long userId, Integer page, Integer limit) {
        long current = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        Page<ReferralCommission> pg = new Page<>(current, size);
        QueryWrapper<ReferralCommission> qw = new QueryWrapper<>();
        qw.lambda().eq(ReferralCommission::getUserId, userId)
                .eq(ReferralCommission::getType, 1)
                .orderByDesc(ReferralCommission::getId);
        IPage<ReferralCommission> result = iReferralCommissionService.page(pg, qw);
        List<DistributionOrderVo> list = result.getRecords().stream()
                .map(this::toOrderVo).collect(Collectors.toList());
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    @Override
    public Map<String, String> qrcode(Long userId) {
        UserEntity user = iUserService.getById(userId);
        Map<String, String> data = new HashMap<>();
        String invitationCode = user == null ? "" : StringUtils.defaultString(user.getInvitationCode());
        String inviteUrl = buildInviteUrl(invitationCode);
        data.put("invitationCode", invitationCode);
        data.put("inviteCode", invitationCode);
        data.put("inviteUrl", inviteUrl);
        data.put("h5Domain", resolveH5Domain());
        data.put("shareText", buildInviteShareText(invitationCode, inviteUrl));
        data.put("nickname", resolveNickname(user));
        data.put("phone", user == null ? "" : StringUtils.defaultString(user.getPhone()));
        data.put("avatar", user == null ? "" : StringUtils.defaultString(user.getAvatar()));
        return data;
    }

    /** 用户端 H5 域名（邀请链接 / 扫码注册用） */
    private String resolveH5Domain() {
        String domain = ConfigUtil.getConfigValueOrDefault("sys_h5_domain");
        if (StringUtils.isBlank(domain)) {
            return "";
        }
        domain = domain.trim().replaceAll("/+$", "");
        // 配置里若误填 API context-path，去掉后再拼前端页面路径
        if (domain.endsWith("/sqx_fast")) {
            domain = domain.substring(0, domain.length() - "/sqx_fast".length());
        }
        return domain;
    }

    private String buildInviteUrl(String invitationCode) {
        if (StringUtils.isBlank(invitationCode)) {
            return "";
        }
        String domain = resolveH5Domain();
        if (StringUtils.isBlank(domain)) {
            return "";
        }
        return domain + "/pages/auth/login?invitationCode=" + invitationCode;
    }

    private String buildInviteShareText(String invitationCode, String inviteUrl) {
        StringBuilder sb = new StringBuilder();
        sb.append("【社区康养】邀请你一起加入！\n");
        if (StringUtils.isNotBlank(invitationCode)) {
            sb.append("我的邀请码：").append(invitationCode).append('\n');
        }
        sb.append("扫码或打开链接注册，即可绑定邀请关系，一起享受社区健康服务与分享收益。");
        if (StringUtils.isNotBlank(inviteUrl)) {
            sb.append("\n链接：").append(inviteUrl);
        }
        return sb.toString();
    }

    @Override
    public DistributionTeamSummaryVo teamSummary(Long userId) {
        UserEntity me = iUserService.getById(userId);
        DistributionTeamSummaryVo vo = new DistributionTeamSummaryVo();
        String myCode = me == null ? "" : StringUtils.defaultString(me.getInvitationCode());
        long level1 = StringUtils.isBlank(myCode) ? 0L : countLevel1(myCode);
        long level2 = StringUtils.isBlank(myCode) ? 0L : countLevel2(myCode);
        BigDecimal total = resolveTotalEarnings(me, userId);

        BigDecimal l1Rate = resolveLevel1Rate(me);
        BigDecimal l2Rate = resolveLevel2Rate(me);
        String l1Text = toPercentText(l1Rate);
        String l2Text = toPercentText(l2Rate);

        vo.setLevel1Count(level1);
        vo.setLevel2Count(level2);
        vo.setInviteCount(level1 + level2);
        vo.setTotalEarnings(total);
        vo.setLevel1RateText(l1Text);
        vo.setLevel2RateText(l2Text);
        List<String> tips = new ArrayList<>();
        tips.add("一级好友消费奖励 " + l1Text);
        tips.add("二级好友消费奖励 " + l2Text);
        vo.setRebateTips(tips);
        return vo;
    }

    @Override
    public AppPageVo<DistributionTeamMemberVo> teamMembers(Long userId, Integer level, Integer page, Integer limit) {
        long current = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        int lv = level == null || level < 1 ? 1 : Math.min(level, 2);

        UserEntity me = iUserService.getById(userId);
        String myCode = me == null ? "" : StringUtils.defaultString(me.getInvitationCode());
        if (StringUtils.isBlank(myCode)) {
            return AppPageVo.of(Collections.emptyList(), 0, current, size);
        }

        Page<UserEntity> pg = new Page<>(current, size);
        IPage<UserEntity> result;
        if (lv == 1) {
            result = iUserService.page(pg, new QueryWrapper<UserEntity>().lambda()
                    .and(w -> w.eq(UserEntity::getInviterCode, myCode)
                            .or(o -> o.eq(UserEntity::getSuperiorInvitationCode, myCode)
                                    .and(a -> a.isNull(UserEntity::getInviterCode)
                                            .or().eq(UserEntity::getInviterCode, ""))))
                    .orderByDesc(UserEntity::getCreateTime));
        } else {
            List<String> l1Codes = listLevel1InviteCodes(myCode);
            if (l1Codes.isEmpty()) {
                // 仅新模型二级：superior=我
                result = iUserService.page(pg, new QueryWrapper<UserEntity>().lambda()
                        .eq(UserEntity::getSuperiorInvitationCode, myCode)
                        .isNotNull(UserEntity::getInviterCode)
                        .ne(UserEntity::getInviterCode, "")
                        .orderByDesc(UserEntity::getCreateTime));
            } else {
                result = iUserService.page(pg, new QueryWrapper<UserEntity>().lambda()
                        .and(w -> w
                                .and(m -> m.eq(UserEntity::getSuperiorInvitationCode, myCode)
                                        .isNotNull(UserEntity::getInviterCode)
                                        .ne(UserEntity::getInviterCode, ""))
                                .or(o -> o.in(UserEntity::getSuperiorInvitationCode, l1Codes)
                                        .and(a -> a.isNull(UserEntity::getInviterCode)
                                                .or().eq(UserEntity::getInviterCode, ""))))
                        .orderByDesc(UserEntity::getCreateTime));
            }
        }

        long offset = (current - 1) * size;
        List<DistributionTeamMemberVo> list = new ArrayList<>();
        for (int i = 0; i < result.getRecords().size(); i++) {
            UserEntity u = result.getRecords().get(i);
            DistributionTeamMemberVo item = new DistributionTeamMemberVo();
            item.setIndex(offset + i + 1);
            item.setUserId(u.getUserId());
            item.setAvatar(StringUtils.defaultString(u.getAvatar()));
            item.setNickname(resolveNickname(u));
            item.setJoinTime(u.getCreateTime() == null ? "" : u.getCreateTime().format(DAY_FMT));
            list.add(item);
        }
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    @Override
    public DistributionEarningsSummaryVo earningsSummary(Long userId) {
        List<ReferralCommission> all = listOrderCommissions(userId);

        BigDecimal l1 = BigDecimal.ZERO;
        BigDecimal l2 = BigDecimal.ZERO;
        long l1Count = 0;
        long l2Count = 0;
        for (ReferralCommission rc : all) {
            int lv = rc.getLevel() != null && rc.getLevel() == 2 ? 2 : 1;
            BigDecimal amount = rc.getAmount() == null ? BigDecimal.ZERO : rc.getAmount();
            if (lv == 2) {
                l2 = l2.add(amount);
                l2Count++;
            } else {
                l1 = l1.add(amount);
                l1Count++;
            }
        }

        DistributionEarningsSummaryVo vo = new DistributionEarningsSummaryVo();
        vo.setLevel1Earnings(l1);
        vo.setLevel2Earnings(l2);
        UserEntity me = iUserService.getById(userId);
        vo.setTotalEarnings(resolveTotalEarnings(me, userId));
        vo.setLevel1Count(l1Count);
        vo.setLevel2Count(l2Count);
        return vo;
    }

    @Override
    public AppPageVo<DistributionEarnItemVo> earnings(Long userId, Integer level, Integer page, Integer limit) {
        long current = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        int lv = level == null || level < 1 ? 1 : Math.min(level, 2);

        List<ReferralCommission> all = listOrderCommissions(userId);
        List<ReferralCommission> filtered = all.stream()
                .filter(rc -> {
                    int recordLevel = rc.getLevel() != null && rc.getLevel() == 2 ? 2 : 1;
                    return recordLevel == lv;
                })
                .collect(Collectors.toList());

        long total = filtered.size();
        int from = (int) Math.min((current - 1) * size, total);
        int to = (int) Math.min(from + size, total);
        List<ReferralCommission> pageRecords = filtered.subList(from, to);

        Set<Long> orderIds = pageRecords.stream()
                .map(ReferralCommission::getOrderId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, MallOrder> orderMap = orderIds.isEmpty() ? Collections.emptyMap()
                : iMallOrderService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(MallOrder::getId, o -> o, (a, b) -> a));
        Set<Long> buyerIds = orderMap.values().stream()
                .map(MallOrder::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> buyerMap = buyerIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(buyerIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<DistributionEarnItemVo> list = new ArrayList<>();
        for (int i = 0; i < pageRecords.size(); i++) {
            ReferralCommission rc = pageRecords.get(i);
            DistributionEarnItemVo item = new DistributionEarnItemVo();
            item.setIndex(from + i + 1L);
            item.setId(rc.getId());
            item.setReward(rc.getAmount() == null ? BigDecimal.ZERO : rc.getAmount());
            item.setLevel(lv);
            item.setCreatedAt(rc.getCreateTime() == null ? "" : rc.getCreateTime().format(FMT));

            MallOrder order = rc.getOrderId() == null ? null : orderMap.get(rc.getOrderId());
            UserEntity buyer = order == null || order.getUserId() == null ? null : buyerMap.get(order.getUserId());
            item.setAvatar(buyer == null ? "" : StringUtils.defaultString(buyer.getAvatar()));
            item.setNickname(resolveNickname(buyer));
            if (StringUtils.isBlank(item.getNickname())) {
                item.setNickname("用户");
            }
            list.add(item);
        }
        return AppPageVo.of(list, total, current, size);
    }

    private List<ReferralCommission> listOrderCommissions(Long userId) {
        return iReferralCommissionService.list(new QueryWrapper<ReferralCommission>().lambda()
                .eq(ReferralCommission::getUserId, userId)
                .eq(ReferralCommission::getType, 1)
                .orderByDesc(ReferralCommission::getId));
    }

    private long countLevel1(String myCode) {
        return iUserService.count(new QueryWrapper<UserEntity>().lambda()
                .and(w -> w.eq(UserEntity::getInviterCode, myCode)
                        .or(o -> o.eq(UserEntity::getSuperiorInvitationCode, myCode)
                                .and(a -> a.isNull(UserEntity::getInviterCode)
                                        .or().eq(UserEntity::getInviterCode, "")))));
    }

    private long countLevel2(String myCode) {
        // 新模型：我是别人的二级（superior=我，且已有一级 inviter）
        long modern = iUserService.count(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getSuperiorInvitationCode, myCode)
                .isNotNull(UserEntity::getInviterCode)
                .ne(UserEntity::getInviterCode, ""));
        // 旧模型兼容：一级好友的下级（其 superior=一级码，且 inviter 仍为空）
        List<String> l1Codes = listLevel1InviteCodes(myCode);
        if (l1Codes.isEmpty()) {
            return modern;
        }
        long legacy = iUserService.count(new QueryWrapper<UserEntity>().lambda()
                .in(UserEntity::getSuperiorInvitationCode, l1Codes)
                .and(a -> a.isNull(UserEntity::getInviterCode).or().eq(UserEntity::getInviterCode, "")));
        return modern + legacy;
    }

    private List<String> listLevel1InviteCodes(String myCode) {
        if (StringUtils.isBlank(myCode)) {
            return Collections.emptyList();
        }
        List<UserEntity> l1 = iUserService.list(new QueryWrapper<UserEntity>().lambda()
                .and(w -> w.eq(UserEntity::getInviterCode, myCode)
                        .or(o -> o.eq(UserEntity::getSuperiorInvitationCode, myCode)
                                .and(a -> a.isNull(UserEntity::getInviterCode)
                                        .or().eq(UserEntity::getInviterCode, ""))))
                .select(UserEntity::getInvitationCode));
        return l1.stream()
                .map(UserEntity::getInvitationCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    private BigDecimal resolveLevel1Rate(UserEntity me) {
        if (me != null && me.getZhiRate() != null && me.getZhiRate().compareTo(BigDecimal.ZERO) > 0) {
            return me.getZhiRate();
        }
        return resolveConfigRate(ReferralConstant.config.FIRST_COMMISSION, DEFAULT_L1_RATE);
    }

    private BigDecimal resolveLevel2Rate(UserEntity me) {
        if (me != null && me.getFeiRate() != null && me.getFeiRate().compareTo(BigDecimal.ZERO) > 0) {
            return me.getFeiRate();
        }
        return resolveConfigRate(ReferralConstant.config.SECOND_COMMISSION, DEFAULT_L2_RATE);
    }

    private BigDecimal resolveConfigRate(String key, BigDecimal fallback) {
        try {
            String rateStr = iSysConfigService.getConfigValue(key);
            if (StringUtils.isNotBlank(rateStr)) {
                return new BigDecimal(rateStr.trim());
            }
        } catch (Exception ignored) {
            String rateStr = ConfigUtil.getConfigValueOrDefault(key);
            if (StringUtils.isNotBlank(rateStr)) {
                try {
                    return new BigDecimal(rateStr.trim());
                } catch (NumberFormatException ignored2) {
                    // fall through
                }
            }
        }
        return fallback;
    }

    private String toPercentText(BigDecimal rate) {
        if (rate == null) {
            return "0%";
        }
        return rate.multiply(BigDecimal.valueOf(100))
                .stripTrailingZeros()
                .toPlainString() + "%";
    }

    private String resolveNickname(UserEntity user) {
        if (user == null) {
            return "";
        }
        if (StringUtils.isNotBlank(user.getUserName())) {
            return user.getUserName();
        }
        if (StringUtils.isNotBlank(user.getRealName())) {
            return user.getRealName();
        }
        if (StringUtils.isNotBlank(user.getPhone())) {
            String phone = user.getPhone();
            if (phone.length() >= 7) {
                return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
            }
            return phone;
        }
        return "用户";
    }

    private ReferralUserCommission ensureCommission(Long userId) {
        ReferralUserCommission commission = iReferralUserCommissionService.getByUserId(userId);
        if (commission == null) {
            commission = new ReferralUserCommission();
            commission.setUserId(userId);
            commission.setCommission(BigDecimal.ZERO);
            iReferralUserCommissionService.save(commission);
        }
        return commission;
    }

    private DistributionOrderVo toOrderVo(ReferralCommission rc) {
        DistributionOrderVo vo = new DistributionOrderVo();
        vo.setId(rc.getId());
        vo.setCommission(rc.getAmount());
        vo.setCreatedAt(rc.getCreateTime() == null ? "" : rc.getCreateTime().format(FMT));

        MallOrder order = null;
        if (rc.getOrderId() != null) {
            order = iMallOrderService.getById(rc.getOrderId());
        }
        if (order != null) {
            vo.setOrderId(order.getOrderNo());
            vo.setAmount(order.getPayAmount());
            vo.setStatus(resolveStatus(order));
            List<OrderItem> items = iOrderItemService.list(new QueryWrapper<OrderItem>().lambda()
                    .eq(OrderItem::getOrderId, order.getId())
                    .last("LIMIT 1"));
            if (!items.isEmpty()) {
                vo.setProductName(items.get(0).getProductName());
                vo.setImage(items.get(0).getProductImage());
            }
        } else {
            vo.setOrderId(String.valueOf(rc.getOrderId()));
            vo.setAmount(rc.getAmount());
            vo.setStatus("settled");
        }
        if (StringUtils.isBlank(vo.getProductName())) {
            vo.setProductName(StringUtils.defaultIfBlank(rc.getTitle(), "推广订单"));
        }
        return vo;
    }

    private String resolveStatus(MallOrder order) {
        if (order.getStatus() == null) {
            return "pending";
        }
        if (Objects.equals(order.getStatus(), OrderStatus.COMPLETED.getCode())) {
            return "settled";
        }
        if (Objects.equals(order.getStatus(), OrderStatus.CANCELLED.getCode())) {
            return "expired";
        }
        return "pending";
    }
}
