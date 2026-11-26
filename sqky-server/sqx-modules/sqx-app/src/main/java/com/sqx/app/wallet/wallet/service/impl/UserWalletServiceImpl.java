package com.sqx.app.wallet.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.*;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.app.wallet.wallet.domain.vo.WalletRechargeResultVo;
import com.sqx.app.wallet.wallet.enums.Operator;
import com.sqx.app.wallet.wallet.service.UserWalletService;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.common.shiro.utils.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用户钱包主表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:09:58
 */
@Slf4j
@Service
public class UserWalletServiceImpl implements UserWalletService {

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Resource
    private IMallOrderService iMallOrderService;

    private static final BigDecimal RECHARGE_MAX = new BigDecimal("5000");

    @Override
    public void saveInfo(UserWalletSaveBo userWalletSaveBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletSaveBo, userWallet);

        iUserWalletService.save(userWallet);
    }

    @Override
    public IPage<UserWalletVo> pageInfo(UserWalletPageBo userWalletPageBo) {
        Page<UserWallet> initPage = PageUtil.initPage(userWalletPageBo.getPage(), userWalletPageBo.getLimit());

        QueryWrapper<UserWallet> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Objects.nonNull(userWalletPageBo.getUserId()), UserWallet::getUserId, userWalletPageBo.getUserId())
                .orderByDesc(UserWallet::getCreateTime);

        IPage<UserWallet> iPage = iUserWalletService.page(initPage, queryWrapper);
        List<UserWalletVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (UserWallet record : iPage.getRecords()) {
                UserWalletVo vo = new UserWalletVo();
                BeanUtils.copyProperties(record, vo);

                voList.add(vo);
            }
        }

        IPage<UserWalletVo> voIPage = PageUtil.copyPage(iPage, voList);
        return voIPage;
    }

    @Override
    public UserWalletVo info(UserWalletInfoBo userWalletInfoBo) {
        UserWallet userWallet = iUserWalletService.getById(userWalletInfoBo.getId());
        if (Objects.isNull(userWallet)) {
            throw new BizException("信息不存在");
        }

        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(userWallet, vo);
        return vo;
    }

    @Override
    public void updateInfo(UserWalletUpdateBo userWalletUpdateBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletUpdateBo, userWallet);

        iUserWalletService.updateById(userWallet);
    }

    @Override
    public void delete(UserWalletInfoBo userWalletInfoBo) {
        iUserWalletService.removeById(userWalletInfoBo.getId());
    }

    @Override
    public UserWalletVo wallet() {
        Long userId = UserContextHolder.getAppUserId();
        UserWallet userWallet = getOrCreate(userId);
        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(userWallet, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public WalletRechargeResultVo recharge(Long userId, WalletRechargeBo bo) {
        if (userId == null || bo == null || bo.getAmount() == null) {
            throw new BizException("参数错误");
        }
        BigDecimal amount = bo.getAmount().setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(BigDecimal.ONE) < 0) {
            throw new BizException("单次充值不少于1元");
        }
        if (amount.compareTo(RECHARGE_MAX) > 0) {
            throw new BizException("单次充值不超过5000元");
        }
        String channel = StringUtils.defaultIfBlank(bo.getPayChannel(), "alipay").trim().toLowerCase();
        if (!"alipay".equals(channel) && !"wxpay".equals(channel) && !"wx".equals(channel) && !"ali".equals(channel)) {
            throw new BizException("请选择微信或支付宝支付");
        }
        if ("wx".equals(channel)) {
            channel = "wxpay";
        }
        if ("ali".equals(channel)) {
            channel = "alipay";
        }

        getOrCreate(userId);
        String orderNo = "WR" + GenUtil.genOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(BusinessType.WALLET.getCode());
        order.setBusinessType(BusinessType.WALLET.getCode());
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(amount);
        order.setShippingAmount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setTotalAmount(amount);
        order.setPayAmount(amount);
        order.setPayMethod(channel);
        order.setRemark("零钱充值");
        iMallOrderService.save(order);

        WalletRechargeResultVo vo = new WalletRechargeResultVo();
        vo.setOrderId(orderNo);
        vo.setPayAmount(amount);
        vo.setPayChannel(channel);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void creditOnRechargePaid(Long userId, String orderNo, BigDecimal amount, String payChannel) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        // 幂等：同一充值订单只入账一次（bizId=订单主键）
        Long orderPk = null;
        MallOrder paidOrder = iMallOrderService.getOne(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (paidOrder != null) {
            orderPk = paidOrder.getId();
            long exists = iUserWalletTransactionService.count(new LambdaQueryWrapper<UserWalletTransaction>()
                    .eq(UserWalletTransaction::getUserId, userId)
                    .eq(UserWalletTransaction::getTransactionType, 1)
                    .eq(UserWalletTransaction::getBizId, orderPk)
                    .last("LIMIT 1"));
            if (exists > 0) {
                return;
            }
        }
        getOrCreate(userId);
        iUserWalletService.incr(userId, amount);
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setAmount(amount);
        tx.setTransactionType(1);
        tx.setDirection(1);
        tx.setBizId(orderPk);
        tx.setStatus(2);
        tx.setTitle("在线充值");
        tx.setDescription("充值订单 " + orderNo);
        tx.setExtraData(StringUtils.defaultIfBlank(payChannel, "wxpay"));
        iUserWalletTransactionService.save(tx);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void withdraw(Long userId, WalletWithdrawBo bo) {
        if (userId == null || bo == null || bo.getAmount() == null) {
            throw new BizException("参数错误");
        }
        BigDecimal amount = bo.getAmount().setScale(2, RoundingMode.HALF_UP);
        // 与 withdrawal_account.type 一致：1支付宝 2微信
        int accountType = bo.getAccountType() == null ? 1 : bo.getAccountType();
        if (accountType != 1 && accountType != 2) {
            throw new BizException("提现账户类型无效");
        }
        WithdrawalAccount account = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, userId)
                .eq(WithdrawalAccount::getType, accountType)
                .last("LIMIT 1"));
        if (account == null) {
            throw new BizException(accountType == 2 ? "请先上传微信收款二维码" : "尚未绑定该渠道收款账户，请先绑定");
        }
        if (accountType == 2 && StringUtils.isBlank(account.getQrCode())) {
            throw new BizException("请先上传微信收款二维码");
        }
        if (accountType == 1 && (StringUtils.isBlank(account.getAccountName()) || StringUtils.isBlank(account.getAccountNumber()))) {
            throw new BizException("请先完善支付宝收款账户");
        }

        BigDecimal min = parseDecimalConfig(ReferralConstant.withdraw.SYS_WITHDRAW_MIN, new BigDecimal("10"));
        BigDecimal max = parseDecimalConfig(ReferralConstant.withdraw.SYS_WITHDRAW_MAX, new BigDecimal("5000"));
        BigDecimal rate = parseDecimalConfig(ReferralConstant.withdraw.SYS_WITHDRAW_RATE, new BigDecimal("0.01"));
        if (amount.compareTo(min) < 0) {
            throw new BizException("单次提现不少于 ¥" + min.stripTrailingZeros().toPlainString());
        }
        if (amount.compareTo(max) > 0) {
            throw new BizException("单次提现不超过 ¥" + max.stripTrailingZeros().toPlainString());
        }

        UserWallet wallet = getOrCreate(userId);
        if (wallet.getAmount() == null || wallet.getAmount().compareTo(amount) < 0) {
            throw new BizException("钱包余额不足");
        }

        BigDecimal serviceFee = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal actualAmount = amount.subtract(serviceFee);
        if (actualAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("实际到账金额无效");
        }

        iUserWalletService.decr(userId, amount);

        // withdraw_record.account_type：1微信 2支付宝（与账户表相反）
        int recordAccountType = accountType == 1 ? 2 : 1;

        WithdrawRecord record = new WithdrawRecord();
        record.setUserId(userId);
        record.setBizSource(2);
        record.setAmount(amount);
        record.setServiceFee(serviceFee);
        record.setActualAmount(actualAmount);
        record.setAccountType(recordAccountType);
        record.setStatus(1);
        iWithdrawRecordService.save(record);

        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setAmount(amount);
        tx.setTransactionType(4);
        tx.setDirection(2);
        tx.setBizType(4);
        tx.setBizId(record.getId());
        tx.setStatus(2);
        tx.setTitle("零钱提现");
        tx.setDescription("提现申请，手续费 "
                + serviceFee.stripTrailingZeros().toPlainString()
                + "，预计到账 "
                + actualAmount.stripTrailingZeros().toPlainString());
        iUserWalletTransactionService.save(tx);
    }

    private UserWallet getOrCreate(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("LIMIT 1"));
        if (wallet != null) {
            return wallet;
        }
        wallet = new UserWallet();
        wallet.setUserId(userId);
        wallet.setAmount(BigDecimal.ZERO);
        iUserWalletService.save(wallet);
        return wallet;
    }

    private BigDecimal parseDecimalConfig(String key, BigDecimal def) {
        String raw = ConfigUtil.getConfigValueOrDefault(key);
        if (StringUtils.isBlank(raw)) {
            return def;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception e) {
            return def;
        }
    }

    @Override
    public void updateAmount(UserWalletUpdateAmountBo userWalletUpdateAmountBo) {
        if (userWalletUpdateAmountBo.getUserId() == null) {
            throw new BizException("用户ID不能为空");
        }
        if (userWalletUpdateAmountBo.getAmount() == null
                || userWalletUpdateAmountBo.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("金额必须大于0");
        }
        // 无钱包时先建空钱包，避免 incr 更新 0 行
        getOrCreate(userWalletUpdateAmountBo.getUserId());

        if (Objects.equals(Operator.INCR.getValue(), userWalletUpdateAmountBo.getOperator())) {
            iUserWalletService.incr(userWalletUpdateAmountBo.getUserId(), userWalletUpdateAmountBo.getAmount());
            recordTransaction(userWalletUpdateAmountBo, 1, "管理员增加余额", String.format("管理员增加余额: %s", userWalletUpdateAmountBo.getAmount()));
            return;
        }

        if (Objects.equals(Operator.DECR.getValue(), userWalletUpdateAmountBo.getOperator())) {
            iUserWalletService.decr(userWalletUpdateAmountBo.getUserId(), userWalletUpdateAmountBo.getAmount());
            recordTransaction(userWalletUpdateAmountBo, 2, "管理员扣除余额", String.format("管理员扣除余额: %s", userWalletUpdateAmountBo.getAmount()));
            return;
        }

        log.error("不支持的操作: [{}]", userWalletUpdateAmountBo.getOperator());
        throw new BizException("不支持的操作");
    }
    /**
     * 记录钱包交易流水
     */
    private void recordTransaction(UserWalletUpdateAmountBo bo, int direction, String title, String description) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(bo.getUserId());
        transaction.setAmount(bo.getAmount());
        transaction.setTransactionType(5);
        transaction.setStatus(2);
        transaction.setDirection(direction);
        transaction.setTitle(title);
        transaction.setDescription(description);

        try {
            iUserWalletTransactionService.save(transaction);
        } catch (Exception e) {
            log.warn("保存交易记录失败，用户ID: {}, 金额: {}", bo.getUserId(), bo.getAmount(), e);
        }
    }

}
