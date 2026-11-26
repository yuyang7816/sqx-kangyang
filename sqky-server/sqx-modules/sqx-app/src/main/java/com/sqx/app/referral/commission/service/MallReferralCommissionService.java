package com.sqx.app.referral.commission.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.support.ReferralConfigHelper;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 商城订单完成后结算一/二级分佣（支付时不结算，避免取消/退款回滚）。
 */
@Slf4j
@Service
public class MallReferralCommissionService {

    private static final BigDecimal DEFAULT_L1 = new BigDecimal("0.10");
    private static final BigDecimal DEFAULT_L2 = new BigDecimal("0.05");

    @Resource
    private IUserService iUserService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private ReferralConfigHelper referralConfigHelper;

    @Transactional(rollbackFor = Exception.class)
    public void settleOnOrderComplete(MallOrder order) {
        if (order == null || order.getId() == null || order.getUserId() == null) {
            return;
        }
        if (!isCommissionableOrderType(order.getOrderType())) {
            return;
        }
        BigDecimal payAmount = order.getPayAmount();
        if (payAmount == null || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        UserEntity buyer = iUserService.getById(order.getUserId());
        if (buyer == null) {
            return;
        }

        String level1Code = firstNonBlank(buyer.getInviterCode(), buyer.getSuperiorInvitationCode());
        String level2Code = null;
        if (StringUtils.isNotBlank(buyer.getInviterCode())
                && StringUtils.isNotBlank(buyer.getSuperiorInvitationCode())
                && !buyer.getInviterCode().equals(buyer.getSuperiorInvitationCode())) {
            level2Code = buyer.getSuperiorInvitationCode();
        }

        settleOneLevel(order, level1Code, 1, payAmount);
        settleOneLevel(order, level2Code, 2, payAmount);
    }

    private void settleOneLevel(MallOrder order, String inviteCode, int level, BigDecimal payAmount) {
        if (StringUtils.isBlank(inviteCode)) {
            return;
        }
        if (iReferralUserCommissionService.countOrderCommission(order.getId(), level) > 0) {
            return;
        }
        UserEntity earner = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getInvitationCode, inviteCode)
                .last("LIMIT 1"));
        if (earner == null) {
            log.warn("分佣邀请人不存在 level={}, code={}, orderId={}", level, inviteCode, order.getId());
            return;
        }
        if (earner.getUserId().equals(order.getUserId())) {
            return;
        }
        BigDecimal rate = resolveRate(earner, level);
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        String title = level == 1 ? "一级分佣" : "二级分佣";
        String description = title + " 订单#" + order.getOrderNo();
        iReferralUserCommissionService.incrInvite(
                order.getId(),
                earner.getUserId(),
                rate,
                payAmount,
                level,
                title,
                description);
    }

    private BigDecimal resolveRate(UserEntity earner, int level) {
        if (level == 1) {
            if (earner.getZhiRate() != null && earner.getZhiRate().compareTo(BigDecimal.ZERO) > 0) {
                return earner.getZhiRate();
            }
            return referralConfigHelper.getRate(ReferralConstant.config.FIRST_COMMISSION, DEFAULT_L1);
        }
        if (earner.getFeiRate() != null && earner.getFeiRate().compareTo(BigDecimal.ZERO) > 0) {
            return earner.getFeiRate();
        }
        return referralConfigHelper.getRate(ReferralConstant.config.SECOND_COMMISSION, DEFAULT_L2);
    }

    /** 商城实物/营销商品订单才分佣；履约类（食堂/上门/问诊）与 VIP/充值不分 */
    private boolean isCommissionableOrderType(String orderType) {
        if (StringUtils.isBlank(orderType)) {
            return true;
        }
        if ("canteen".equals(orderType) || "service".equals(orderType) || "consultation".equals(orderType)) {
            return false;
        }
        if ("vip".equals(orderType) || "wallet".equals(orderType) || "recharge".equals(orderType)) {
            return false;
        }
        return true;
    }

    private static String firstNonBlank(String a, String b) {
        if (StringUtils.isNotBlank(a)) {
            return a.trim();
        }
        if (StringUtils.isNotBlank(b)) {
            return b.trim();
        }
        return null;
    }
}
