package com.sqx.app.referral.constants;

/**
 * @author chengming
 * @since 2026/2/6
 */
public interface ReferralConstant {

    interface withdraw {
        /**
         * 最大提现金额
         */
        String SYS_WITHDRAW_MAX = "sys_withdraw_max";

        /**
         * 最小提现金额
         */
        String SYS_WITHDRAW_MIN = "sys_withdraw_min";

        /**
         * 提现费率
         */
        String SYS_WITHDRAW_RATE = "sys_withdraw_rate";
    }

    interface config {
        /** 官方邀请码（注册未传邀请码时绑定） */
        String OFFICIAL_INVITATION_CODE = "official_invitation_code";
        /** 一级分佣默认比例 */
        String FIRST_COMMISSION = "first_commission";
        /** 二级分佣默认比例 */
        String SECOND_COMMISSION = "second_commission";
    }

}
