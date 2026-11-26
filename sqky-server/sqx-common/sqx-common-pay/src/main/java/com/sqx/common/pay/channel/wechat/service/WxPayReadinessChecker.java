package com.sqx.common.pay.channel.wechat.service;

import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.pay.enums.PayScene;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 微信支付配置就绪检查（缺证书/占位符时返回明确业务错误，避免 500）
 */
@Component
public class WxPayReadinessChecker {

    private static final String PLACEHOLDER_TOKEN = "PLACEHOLDER";
    private static final String PLACEHOLDER_WX_PREFIX = "wx_PLACEHOLDER";

    /**
     * 下单前校验微信小程序支付所需配置
     */
    public void assertJsapiReady() {
        assertReadyByPayScene(PayScene.MA);
    }

    /**
     * 按支付场景校验对应端的 AppId + 商户号/密钥/证书
     */
    public void assertReadyByPayScene(PayScene payScene) {
        assertReady(PayConfigCache.wxAppIdByPayScene(payScene).getCode());
    }

    /**
     * @deprecated 请用 {@link #assertReadyByPayScene(PayScene)}
     */
    @Deprecated
    public void assertReadyByTradeType(String tradeType) {
        assertReadyByPayScene(PayScene.fromLegacyTradeType(tradeType));
    }

    public void assertReady(String appIdConfigKey) {
        String appId = ConfigUtil.getConfigValue(appIdConfigKey);
        if (isBlankOrPlaceholder(appId) || StringUtils.startsWithIgnoreCase(appId, appIdConfigKey)) {
            throw new BizException("微信支付 AppId 未配置，请在管理端填写 " + appIdConfigKey
                    + "（勿用 wx_PLACEHOLDER_*）");
        }

        String mchId = ConfigUtil.getConfigValue(PayConfigCache.WX_MCH_ID.getCode());
        if (isBlankOrPlaceholder(mchId)) {
            throw new BizException("微信支付商户号未配置，请在管理端填写 "
                    + PayConfigCache.WX_MCH_ID.getCode());
        }

        String mchKey = ConfigUtil.getConfigValue(PayConfigCache.WX_MCH_KEY.getCode());
        if (isBlankOrPlaceholder(mchKey)) {
            throw new BizException("微信支付 API 密钥未配置，请在管理端填写 "
                    + PayConfigCache.WX_MCH_KEY.getCode());
        }

        String keyPath = ConfigUtil.getConfigValue(PayConfigCache.WX_KEY_PATH.getCode());
        if (StringUtils.isBlank(keyPath) || isBlankOrPlaceholder(keyPath)) {
            throw new BizException("微信支付证书未配置，请填写 "
                    + PayConfigCache.WX_KEY_PATH.getCode());
        }
//        File certFile = new File(keyPath);
//        if (!certFile.isFile()) {
//            throw new BizException("微信支付证书文件不存在：" + keyPath + "，本地联调请使用 mockPay");
//        }
    }

    /**
     * 识别空值与各类占位符：PLACEHOLDER_*、wx_PLACEHOLDER_*、*PLACEHOLDER*
     */
    boolean isBlankOrPlaceholder(String value) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        String trimmed = value.trim();
        if (StringUtils.startsWithIgnoreCase(trimmed, PLACEHOLDER_WX_PREFIX)) {
            return true;
        }
        if (StringUtils.startsWithIgnoreCase(trimmed, PLACEHOLDER_TOKEN)) {
            return true;
        }
        return StringUtils.containsIgnoreCase(trimmed, PLACEHOLDER_TOKEN);
    }
}
