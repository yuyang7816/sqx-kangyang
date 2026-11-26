package com.sqx.common.pay.channel.wechat.enums;

import com.sqx.common.core.exception.BizException;

/**
 * 微信交易类型。
 * code：业务侧统一用 JSAPI/H5/APP；
 * wxApiCode：调用微信统一下单时的 trade_type（H5 对应 MWEB）。
 * AppId / openid 请按 PayScene 选择，不要用本枚举推断端类型。
 */
public enum WxTradeType {

    JSAPI("JSAPI", "JSAPI", "小程序/公众号支付"),
    NATIVE("NATIVE", "NATIVE", "原生扫码支付"),
    APP("APP", "APP", "app支付"),
    H5("H5", "MWEB", "H5支付"),
    ;

    private final String code;
    private final String wxApiCode;
    private final String desc;

    WxTradeType(String code, String wxApiCode, String desc) {
        this.code = code;
        this.wxApiCode = wxApiCode;
        this.desc = desc;
    }

    public static WxTradeType fromCode(String code) {
        for (WxTradeType tradeType : WxTradeType.values()) {
            if (tradeType.code.equals(code) || tradeType.wxApiCode.equals(code)) {
                return tradeType;
            }
        }

        throw new BizException("不支持的交易类型: " + code);
    }

    public String getCode() {
        return code;
    }

    /** 微信统一下单 trade_type（H5 → MWEB） */
    public String getWxApiCode() {
        return wxApiCode;
    }

    public String getDesc() {
        return desc;
    }
}
