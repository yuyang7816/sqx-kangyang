package com.sqx.common.pay.utils;

import com.sqx.common.pay.enums.PayChannel;
import org.apache.commons.lang3.StringUtils;

/**
 * 订单 payMethod ↔ 支付渠道 映射。
 * 约定：小程序微信支付存 wxpay；H5 支付宝存 alipay；回调可能短暂写入 wx/ali。
 */
public final class PayMethodUtils {

    private PayMethodUtils() {
    }

    /** 统一落库：wx/wxpay → wxpay；ali/alipay → alipay；其它原样 */
    public static String normalizeStoredPayMethod(String payMethodOrChannel) {
        if (StringUtils.isBlank(payMethodOrChannel)) {
            return payMethodOrChannel;
        }
        String m = payMethodOrChannel.trim().toLowerCase();
        if (isWx(m)) {
            return "wxpay";
        }
        if (isAli(m)) {
            return "alipay";
        }
        return payMethodOrChannel.trim();
    }

    /**
     * 按支付方式解析退款渠道。
     * @return wx / ali；钱包/mock/未知返回 null（调用方应跳过渠道退款）
     */
    public static String resolveRefundChannel(String payMethod) {
        if (StringUtils.isBlank(payMethod)) {
            return null;
        }
        String m = payMethod.trim().toLowerCase();
        if (isWalletOrMock(m)) {
            return null;
        }
        if (isAli(m)) {
            return PayChannel.ALI.getValue();
        }
        if (isWx(m)) {
            return PayChannel.WX.getValue();
        }
        return null;
    }

    private static boolean isWx(String m) {
        return "wx".equals(m) || "wxpay".equals(m) || "wechat".equals(m) || m.contains("wx");
    }

    private static boolean isAli(String m) {
        return "ali".equals(m) || "alipay".equals(m) || m.contains("ali");
    }

    private static boolean isWalletOrMock(String m) {
        return "wallet".equals(m) || "mock".equals(m);
    }
}
