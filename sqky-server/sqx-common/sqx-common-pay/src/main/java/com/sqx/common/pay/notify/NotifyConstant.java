package com.sqx.common.pay.notify;

/**
 * 支付回调路径常量（相对 context-path）。
 * 完整对外 URL 请用 {@link PayNotifyUrlUtil#build(String, String, String)}。
 */
public interface NotifyConstant {

    /**
     * 支付宝回调相对路径（不含 context-path）
     */
    String ALI_NOTIFY_PATH = "/app/base/pay/notify/ali";

    /**
     * 微信回调相对路径（不含 context-path）
     */
    String WX_NOTIFY_PATH = "/app/base/pay/notify/wx";
}
