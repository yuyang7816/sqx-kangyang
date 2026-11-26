package com.sqx.common.pay.channel.wechat.domain;

import lombok.Data;

/**
 * @author chengming
 * @since 2026/1/9
 */
@Data
public class WxPayConfig {

    /**
     * APP微信app appid
     */
    private String appId;

    /**
     * jsapi小程序 appid
     */
    private String jsAppId;

    /**
     * h5公众号 appid
     */
    private String h5AppId;

    /**
     * 商户ID
     */
    private String mchId;

    /**
     * 商户key
     */
    private String mchKey;

    /**
     * v2版本p12证书路径
     */
    private String keyPath;
}
