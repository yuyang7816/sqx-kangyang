package com.sqx.common.pay.constants;

import java.util.List;
import java.util.Map;

/**
 * @author chengming
 * @since 2026/2/11
 */
public interface PayConstant {

    // 微信
    interface Wx {
        /**
         * 微信商户号mchId
         */
        String MCH_ID = "pay_wechat_mch_id";
        /**
         * 微信商户key
         */
        String MCH_KEY = "pay_wechat_mch_key";
        /**
         * 微信商户支付路径
         */
        String KEY_PATH = "sys_wx_key_path";

        // 用户端 AppId（与 PayConfigCache 一致）
        interface User {
            /**
             * 微信APPappId
             */
            String APP_ID = "sys_wechat_app_appid";
            /**
             * 微信公众号appId
             */
            String MP_APP_ID = "sys_wechat_h5_appid";
            /**
             * 微信小程序appId
             */
            String MA_APP_ID = "sys_wechat_jsapi_appid";
        }

        // 其他端
    }
}
