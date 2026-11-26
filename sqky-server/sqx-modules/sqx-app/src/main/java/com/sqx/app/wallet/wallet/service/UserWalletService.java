package com.sqx.app.wallet.wallet.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.wallet.wallet.domain.bo.*;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.app.wallet.wallet.domain.vo.WalletRechargeResultVo;

import java.math.BigDecimal;

/**
 * 用户钱包主表 服务类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:09:58
 */
public interface UserWalletService {

    void saveInfo(UserWalletSaveBo userWalletSaveBo);

    IPage<UserWalletVo> pageInfo(UserWalletPageBo userWalletPageBo);

    UserWalletVo info(UserWalletInfoBo userWalletInfoBo);

    void updateInfo(UserWalletUpdateBo userWalletUpdateBo);

    void delete(UserWalletInfoBo userWalletInfoBo);

    UserWalletVo wallet();

    void updateAmount(UserWalletUpdateAmountBo userWalletUpdateAmountBo);

    /** 创建零钱充值待支付订单，前端再调 wxpay/alipay */
    WalletRechargeResultVo recharge(Long userId, WalletRechargeBo bo);

    /** 支付成功回调：充值入账（幂等） */
    void creditOnRechargePaid(Long userId, String orderNo, BigDecimal amount, String payChannel);

    /** 零钱提现申请（扣余额 + 生成提现单待审核） */
    void withdraw(Long userId, WalletWithdrawBo bo);
}
