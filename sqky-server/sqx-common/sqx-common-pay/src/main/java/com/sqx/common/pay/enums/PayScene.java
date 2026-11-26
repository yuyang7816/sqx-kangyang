package com.sqx.common.pay.enums;

import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Objects;

/**
 * 微信支付场景（决定用哪个 AppId / openid）。
 * 与微信统一下单的 trade_type（JSAPI/APP/MWEB）分离。
 */
public enum PayScene {

    /** 小程序：小程序 AppId + open_id，trade_type=JSAPI */
    MA("ma", PayTradeType.JSAPI.getCode()),
    /** 公众号内：公众号 AppId + mp_open_id，trade_type=JSAPI */
    MP("mp", PayTradeType.JSAPI.getCode()),
    /** 手机浏览器 H5：公众号/H5 AppId，无 openid，trade_type=MWEB */
    H5("h5", PayTradeType.H5.getCode()),
    /** App：APP AppId，trade_type=APP */
    APP("app", PayTradeType.APP.getCode()),
    ;

    private final String code;
    /** 业务侧交易类型码，再由 WxTradeType 映射为微信 API trade_type */
    private final String tradeType;

    PayScene(String code, String tradeType) {
        this.code = code;
        this.tradeType = tradeType;
    }

    public String getCode() {
        return code;
    }

    public String getTradeType() {
        return tradeType;
    }

    public static PayScene fromCode(String code) {
        if (StringUtils.isBlank(code)) {
            return MA;
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT);
        for (PayScene scene : values()) {
            if (Objects.equals(scene.code, normalized)) {
                return scene;
            }
        }
        throw new BizException("不支持的微信支付场景: " + code);
    }

    /**
     * 兼容旧入参 tradeType：JSAPI→ma，H5→h5，APP→app。
     * 注意：旧 H5 不能代表公众号 JSAPI，公众号请显式传 payScene=mp。
     */
    public static PayScene fromLegacyTradeType(String tradeType) {
        if (StringUtils.isBlank(tradeType)) {
            return MA;
        }
        String normalized = tradeType.trim().toUpperCase(Locale.ROOT);
        if (Objects.equals(normalized, PayTradeType.JSAPI.getCode())) {
            return MA;
        }
        if (Objects.equals(normalized, PayTradeType.H5.getCode())
                || Objects.equals(normalized, "MWEB")) {
            return H5;
        }
        if (Objects.equals(normalized, PayTradeType.APP.getCode())) {
            return APP;
        }
        throw new BizException("不支持的微信交易类型: " + tradeType);
    }
}
