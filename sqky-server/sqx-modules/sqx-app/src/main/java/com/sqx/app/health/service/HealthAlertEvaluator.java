package com.sqx.app.health.service;

import com.sqx.app.health.domain.entity.AlertRule;
import com.sqx.app.health.domain.entity.HealthRecord;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 健康预警阈值评估（纯逻辑，便于单测）
 */
public final class HealthAlertEvaluator {

    private HealthAlertEvaluator() {
    }

    /**
     * 根据规则计算记录状态。
     * 触发上限规则 → high；触发下限规则 → low；同时触发时优先 high。
     */
    public static String evaluateStatus(String metricType, BigDecimal value,
                                        Integer systolic, Integer diastolic,
                                        List<AlertRule> rules) {
        List<AlertRule> triggered = matchTriggeredRules(metricType, value, systolic, diastolic, rules);
        if (triggered.isEmpty()) {
            return "normal";
        }
        boolean hasHigh = false;
        boolean hasLow = false;
        for (AlertRule rule : triggered) {
            if (isUpperBoundRule(rule)) {
                hasHigh = true;
            }
            if (isLowerBoundRule(rule)) {
                hasLow = true;
            }
        }
        if (hasHigh) {
            return "high";
        }
        if (hasLow) {
            return "low";
        }
        return "high";
    }

    /** 匹配触发的预警规则 */
    public static List<AlertRule> matchTriggeredRules(String metricType, BigDecimal value,
                                                      Integer systolic, Integer diastolic,
                                                      List<AlertRule> rules) {
        List<AlertRule> triggered = new ArrayList<>();
        if (rules == null || rules.isEmpty()) {
            return triggered;
        }
        for (AlertRule rule : rules) {
            if (rule.getStatus() == null || rule.getStatus() != 1) {
                continue;
            }
            if (!metricType.equals(rule.getMetricType())) {
                continue;
            }
            if (isRuleTriggered(rule, value, systolic, diastolic)) {
                triggered.add(rule);
            }
        }
        return triggered;
    }

    private static boolean isUpperBoundRule(AlertRule rule) {
        if ("blood_pressure".equals(rule.getMetricType())) {
            return rule.getMaxSystolic() != null || rule.getMaxDiastolic() != null;
        }
        return rule.getMaxValue() != null;
    }

    private static boolean isLowerBoundRule(AlertRule rule) {
        if ("blood_pressure".equals(rule.getMetricType())) {
            return rule.getMinSystolic() != null || rule.getMinDiastolic() != null;
        }
        return rule.getMinValue() != null;
    }

    private static boolean isRuleTriggered(AlertRule rule, BigDecimal value,
                                           Integer systolic, Integer diastolic) {
        if ("blood_pressure".equals(rule.getMetricType())) {
            boolean sysHigh = rule.getMaxSystolic() != null && systolic != null
                    && systolic > rule.getMaxSystolic();
            boolean diaHigh = rule.getMaxDiastolic() != null && diastolic != null
                    && diastolic > rule.getMaxDiastolic();
            boolean sysLow = rule.getMinSystolic() != null && systolic != null
                    && systolic < rule.getMinSystolic();
            boolean diaLow = rule.getMinDiastolic() != null && diastolic != null
                    && diastolic < rule.getMinDiastolic();
            if (rule.getMaxSystolic() != null || rule.getMaxDiastolic() != null) {
                return sysHigh || diaHigh;
            }
            if (rule.getMinSystolic() != null || rule.getMinDiastolic() != null) {
                return sysLow || diaLow;
            }
            return false;
        }
        if (value == null) {
            return false;
        }
        if (rule.getMaxValue() != null && value.compareTo(rule.getMaxValue()) > 0) {
            return true;
        }
        return rule.getMinValue() != null && value.compareTo(rule.getMinValue()) < 0;
    }

    /** 构建触发值描述 */
    public static String buildTriggerValue(HealthRecord record) {
        if ("blood_pressure".equals(record.getMetricType())) {
            return record.getSystolic() + "/" + record.getDiastolic() + " mmHg";
        }
        return record.getValue() + (record.getUnit() != null ? " " + record.getUnit() : "");
    }
}
