package com.sqx.app.referral.user.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;

import java.math.BigDecimal;

/**
 * <p>
 * 用户佣金 服务类
 * </p>
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-04 14:44:53
 */
public interface IReferralUserCommissionService extends IService<ReferralUserCommission> {

    void incr(Long userId, BigDecimal commission);

    ReferralUserCommission getByUserId(Long userId);

    void decr(Long userId, BigDecimal amount);

    /**
     * 邀请人收益到账
     * @param orderId 订单id
     * @param userId 邀请人用户id
     * @param commissionRate 佣金比例
     * @param amount 初始金额
     */
    void incrInvite(Long orderId, Long userId, BigDecimal commissionRate, BigDecimal amount);

    /**
     * 邀请人收益到账（带层级与标题）
     */
    void incrInvite(Long orderId, Long userId, BigDecimal commissionRate, BigDecimal amount,
                    Integer level, String title, String description);

    /**
     * 某订单已产生的订单佣金条数（幂等校验）
     */
    long countOrderCommission(Long orderId);

    /**
     * 某订单指定层级佣金条数（幂等校验）
     */
    long countOrderCommission(Long orderId, Integer level);

    /**
     * 调整用户分销收益 invite_money（可正可负）
     */
    void adjustInviteMoney(Long userId, BigDecimal delta);

    /**
     * 订单金额到账
     * @param userId 用户ID
     * @param orderId 订单号
     * @param amount 订单金额
     */
    void saveOrder(Long userId, Long orderId, BigDecimal amount);

    /**
     * 医生问诊收益入账（可提现余额）
     *
     * @param orderId        商城订单 ID，可空
     * @param doctorUserId   医生绑定的 App 用户 ID
     * @param commissionRate 医生实得比例
     * @param doctorAmount   医生应得金额
     * @param title          流水标题
     * @param description    流水描述
     */
    void incrDoctorConsult(Long orderId, Long doctorUserId, BigDecimal commissionRate,
                           BigDecimal doctorAmount, String title, String description);
}
