package com.sqx.app.referral.user.db.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.commission.enums.Direction;
import com.sqx.app.referral.commission.enums.ReferralCommissionType;
import com.sqx.app.referral.user.db.mapper.ReferralUserCommissionMapper;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * <p>
 * 用户佣金 服务实现类
 * </p>
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-04 14:44:53
 */
@Slf4j
@Service
public class IReferralUserCommissionServiceImpl extends ServiceImpl<ReferralUserCommissionMapper, ReferralUserCommission> implements IReferralUserCommissionService {

    @Resource
    private ReferralUserCommissionMapper referralUserCommissionMapper;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private IUserService iUserService;

    @Override
    public void incr(Long userId, BigDecimal commission) {
        referralUserCommissionMapper.incr(userId, commission);
    }

    @Override
    public ReferralUserCommission getByUserId(Long userId) {
        QueryWrapper<ReferralUserCommission> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ReferralUserCommission::getUserId, userId);

        return this.getOne(queryWrapper);
    }

    @Override
    public void decr(Long userId, BigDecimal amount) {
        referralUserCommissionMapper.decr(userId, amount);
    }

    @Override
    public void incrInvite(Long orderId, Long userId, BigDecimal commissionRate, BigDecimal amount) {
        incrInvite(orderId, userId, commissionRate, amount, 1, "一级分佣", "订单分佣");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void incrInvite(Long orderId, Long userId, BigDecimal commissionRate, BigDecimal amount,
                           Integer level, String title, String description) {
        if (userId == null || amount == null || commissionRate == null) {
            return;
        }
        BigDecimal commission = amount.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
        if (commission.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        ensureAccount(userId);
        this.incr(userId, commission);
        adjustInviteMoney(userId, commission);

        ReferralCommission referralCommission = new ReferralCommission();
        referralCommission.setUserId(userId);
        referralCommission.setOrderId(orderId);
        referralCommission.setRate(commissionRate);
        referralCommission.setAmount(commission);
        referralCommission.setType(ReferralCommissionType.ORDER.getValue());
        referralCommission.setLevel(level);
        referralCommission.setDirection(Direction.INCR.getValue());
        referralCommission.setTitle(title);
        referralCommission.setDescription(description);
        iReferralCommissionService.save(referralCommission);
    }

    @Override
    public long countOrderCommission(Long orderId) {
        if (orderId == null) {
            return 0L;
        }
        return iReferralCommissionService.count(new QueryWrapper<ReferralCommission>().lambda()
                .eq(ReferralCommission::getOrderId, orderId)
                .eq(ReferralCommission::getType, ReferralCommissionType.ORDER.getValue()));
    }

    @Override
    public long countOrderCommission(Long orderId, Integer level) {
        if (orderId == null) {
            return 0L;
        }
        return iReferralCommissionService.count(new QueryWrapper<ReferralCommission>().lambda()
                .eq(ReferralCommission::getOrderId, orderId)
                .eq(ReferralCommission::getType, ReferralCommissionType.ORDER.getValue())
                .eq(level != null, ReferralCommission::getLevel, level));
    }

    @Override
    public void adjustInviteMoney(Long userId, BigDecimal delta) {
        if (userId == null || delta == null || delta.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        iUserService.update(new UpdateWrapper<UserEntity>().lambda()
                .eq(UserEntity::getUserId, userId)
                .setSql("invite_money = IFNULL(invite_money, 0) + (" + delta.toPlainString() + ")"));
    }

    @Override
    public void saveOrder(Long userId, Long orderId, BigDecimal amount) {
//        OmsOrder order = iOmsOrderService.getById(orderId);
//        if (Objects.isNull(order)) {
//            log.error("订单不存在: [{}]", orderId);
//            throw new BizException("订单不存在");
//        }
//
//        UserEntity user = iUserService.getById(order.getUserId());
//        if (Objects.isNull(user)) {
//            log.error("用户不存在: [{}]", order.getUserId());
//            throw new BizException("用户不存在");
//        }
//
//        UserEntity inviteUser = iUserService.getByInvitationCode(user.getSuperiorInvitationCode());
//        if (Objects.isNull(inviteUser)) {
//            log.error("上级用户不存在: [{}]", order.getUserId());
//            throw new BizException("上级用户不存在");
//        }
//
//        // 佣金
//        BigDecimal commission = amount.multiply(inviteUser.getCommissionRate());
//        this.incrInvite(orderId, inviteUser.getUserId(), inviteUser.getCommissionRate(), amount);
//
//        // 律师收益
//        BigDecimal earn = amount.subtract(commission);
//
//        // 律师收益到账
//        this.incr(userId, earn);
//
//        // 记录律师收益明细
//        ReferralCommission referralCommission = new ReferralCommission();
//        referralCommission.setUserId(userId);
//        referralCommission.setOrderId(orderId);
//        referralCommission.setType(2);
//        referralCommission.setAmount(earn);
//        iReferralCommissionService.save(referralCommission);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void incrDoctorConsult(Long orderId, Long doctorUserId, BigDecimal commissionRate,
                                  BigDecimal doctorAmount, String title, String description) {
        if (doctorUserId == null || doctorAmount == null || doctorAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ensureAccount(doctorUserId);
        this.incr(doctorUserId, doctorAmount);

        ReferralCommission referralCommission = new ReferralCommission();
        referralCommission.setUserId(doctorUserId);
        referralCommission.setOrderId(orderId);
        referralCommission.setRate(commissionRate);
        referralCommission.setAmount(doctorAmount);
        referralCommission.setType(ReferralCommissionType.DOCTOR_CONSULT.getValue());
        referralCommission.setDirection(Direction.INCR.getValue());
        referralCommission.setTitle(title);
        referralCommission.setDescription(description);
        iReferralCommissionService.save(referralCommission);
    }

    private void ensureAccount(Long userId) {
        ReferralUserCommission account = getByUserId(userId);
        if (account == null) {
            account = new ReferralUserCommission();
            account.setUserId(userId);
            account.setCommission(BigDecimal.ZERO);
            this.save(account);
        }
    }
}
