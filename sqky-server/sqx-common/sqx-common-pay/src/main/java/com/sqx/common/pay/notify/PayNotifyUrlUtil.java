package com.sqx.common.pay.notify;

import org.apache.commons.lang3.StringUtils;

/**
 * 支付回调 URL 拼接：domain（不含 context-path）+ context-path + 业务路径。
 * 例：https://zxls.xianmaxiong.com + /sqx_fast + /app/base/pay/notify/wx
 */
public final class PayNotifyUrlUtil {

    /** 与 PayController 映射一致：/app/base/pay/notify/{channel} */
    private static final String NOTIFY_PATH = "/app/base/pay/notify/%s";

    private PayNotifyUrlUtil() {
    }

    /**
     * @param domain      对外域名，如 https://zxls.xianmaxiong.com（勿写 sqx_fast）
     * @param contextPath server.servlet.context-path，如 /sqx_fast；空或 / 则不加
     * @param channel     wx / ali
     */
    public static String build(String domain, String contextPath, String channel) {
        String base = trimTrailingSlash(StringUtils.defaultString(domain));
        String cp = normalizeContextPath(contextPath);
        // 若配置误把 context-path 写进 domain，避免重复
        if (StringUtils.isNotBlank(cp) && base.endsWith(cp)) {
            cp = "";
        }
        return base + cp + String.format(NOTIFY_PATH, channel);
    }

    private static String normalizeContextPath(String contextPath) {
        if (StringUtils.isBlank(contextPath)) {
            return "";
        }
        String cp = contextPath.trim();
        if ("/".equals(cp)) {
            return "";
        }
        if (!cp.startsWith("/")) {
            cp = "/" + cp;
        }
        while (cp.endsWith("/") && cp.length() > 1) {
            cp = cp.substring(0, cp.length() - 1);
        }
        return cp;
    }

    private static String trimTrailingSlash(String url) {
        String s = url.trim();
        while (s.endsWith("/") && s.length() > 1) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
