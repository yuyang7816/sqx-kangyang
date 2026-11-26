package com.sqx.app.consultation.support;

import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;

/** 问诊完成后沟通窗口（聊天/电话） */
public final class ConsultCommunicateHelper {

    public static final String CONFIG_DAYS = "biz_consultation_communicate_days_after_complete";
    public static final int DEFAULT_DAYS = 3;
    public static final int STATUS_BOOKED = 3;
    public static final int STATUS_DONE = 4;

    private ConsultCommunicateHelper() {
    }

    public static int resolveDays() {
        String raw = ConfigUtil.getConfigValueOrDefault(CONFIG_DAYS);
        if (StringUtils.isBlank(raw)) {
            return DEFAULT_DAYS;
        }
        try {
            int days = Integer.parseInt(raw.trim());
            return Math.max(0, days);
        } catch (Exception e) {
            return DEFAULT_DAYS;
        }
    }

    /**
     * 已预约可沟通；已完成则在 completeTime 起 N 天内可沟通。
     */
    public static boolean canCommunicate(Integer status, LocalDateTime completeTime) {
        if (Objects.equals(status, STATUS_BOOKED)) {
            return true;
        }
        if (!Objects.equals(status, STATUS_DONE)) {
            return false;
        }
        if (completeTime == null) {
            return false;
        }
        int days = resolveDays();
        if (days <= 0) {
            return false;
        }
        return !LocalDateTime.now().isAfter(completeTime.plusDays(days));
    }

    public static String closedTip() {
        return "问诊已结束超过" + resolveDays() + "天，无法继续沟通";
    }
}
