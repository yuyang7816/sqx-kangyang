package com.sqx.app.health.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.sqx.app.health.domain.entity.AlertRule;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 健康指标判定阈值工具：
 * 正式来源为管理端「预警规则」表；本类负责默认值、规则→App 展示 JSON、以及旧 sys_config 兼容读取。
 */
@Slf4j
public final class HealthMetricThresholds {

    public static final String KEY_BLOOD_PRESSURE = "health_threshold_blood_pressure";
    public static final String KEY_BLOOD_SUGAR = "health_threshold_blood_sugar";
    public static final String KEY_HEART_RATE = "health_threshold_heart_rate";
    public static final String KEY_SLEEP = "health_threshold_sleep";

    /** @deprecated 旧合并键，仅兼容读取 */
    public static final String LEGACY_CONFIG_KEY = "health_metric_thresholds";

    private HealthMetricThresholds() {
    }

    /**
     * 由启用中的预警规则聚合为 App 展示用阈值；规则为空时回落默认值。
     */
    public static ThresholdBundle fromAlertRules(List<AlertRule> rules) {
        ThresholdBundle bundle = defaults();
        if (rules == null || rules.isEmpty()) {
            return bundle;
        }
        for (AlertRule rule : rules) {
            if (rule == null) {
                continue;
            }
            if (rule.getStatus() != null && rule.getStatus() != 1) {
                continue;
            }
            MetricThreshold metric = bundle.byType(rule.getMetricType());
            if (metric == null) {
                continue;
            }
            boolean high = rule.getMaxSystolic() != null || rule.getMaxDiastolic() != null || rule.getMaxValue() != null;
            boolean low = rule.getMinSystolic() != null || rule.getMinDiastolic() != null || rule.getMinValue() != null;
            if (rule.getMaxSystolic() != null) {
                metric.setMaxSystolic(rule.getMaxSystolic());
            }
            if (rule.getMaxDiastolic() != null) {
                metric.setMaxDiastolic(rule.getMaxDiastolic());
            }
            if (rule.getMinSystolic() != null) {
                metric.setMinSystolic(rule.getMinSystolic());
            }
            if (rule.getMinDiastolic() != null) {
                metric.setMinDiastolic(rule.getMinDiastolic());
            }
            if (rule.getMaxValue() != null) {
                metric.setMaxValue(rule.getMaxValue());
            }
            if (rule.getMinValue() != null) {
                metric.setMinValue(rule.getMinValue());
            }
            if (high && StringUtils.isNotBlank(rule.getRuleName())) {
                metric.setHighLabel(rule.getRuleName());
            }
            if (low && StringUtils.isNotBlank(rule.getRuleName())) {
                metric.setLowLabel(rule.getRuleName());
            }
        }
        return bundle;
    }

    /** @deprecated 判定已改走 alert_rule；仅保留兼容旧配置读取 */
    @Deprecated
    public static ThresholdBundle load() {
        ThresholdBundle fallback = defaults();
        ThresholdBundle bundle = new ThresholdBundle();
        bundle.setBloodPressure(loadOne(KEY_BLOOD_PRESSURE, MetricThreshold.class, fallback.getBloodPressure()));
        bundle.setBloodSugar(loadOne(KEY_BLOOD_SUGAR, MetricThreshold.class, fallback.getBloodSugar()));
        bundle.setHeartRate(loadOne(KEY_HEART_RATE, MetricThreshold.class, fallback.getHeartRate()));
        bundle.setSleep(loadOne(KEY_SLEEP, MetricThreshold.class, fallback.getSleep()));

        if (isBlankMetric(bundle.getBloodPressure())
                || isBlankMetric(bundle.getBloodSugar())
                || isBlankMetric(bundle.getHeartRate())
                || isBlankMetric(bundle.getSleep())) {
            ThresholdBundle legacy = loadLegacyBundle();
            if (legacy != null) {
                if (isBlankMetric(bundle.getBloodPressure()) && legacy.getBloodPressure() != null) {
                    bundle.setBloodPressure(legacy.getBloodPressure());
                }
                if (isBlankMetric(bundle.getBloodSugar()) && legacy.getBloodSugar() != null) {
                    bundle.setBloodSugar(legacy.getBloodSugar());
                }
                if (isBlankMetric(bundle.getHeartRate()) && legacy.getHeartRate() != null) {
                    bundle.setHeartRate(legacy.getHeartRate());
                }
                if (isBlankMetric(bundle.getSleep()) && legacy.getSleep() != null) {
                    bundle.setSleep(legacy.getSleep());
                }
            }
        }
        return mergeWithDefaults(bundle, fallback);
    }

    private static <T> T loadOne(String key, Class<T> clazz, T dft) {
        try {
            String raw = ConfigUtil.getConfigValueOrDefault(key);
            if (StringUtils.isBlank(raw)) {
                return dft;
            }
            T parsed = JSON.parseObject(raw, clazz);
            return parsed != null ? parsed : dft;
        } catch (Exception e) {
            log.warn("读取健康阈值配置失败 key={}，使用默认值: {}", key, e.getMessage());
            return dft;
        }
    }

    private static ThresholdBundle loadLegacyBundle() {
        try {
            String raw = ConfigUtil.getConfigValueOrDefault(LEGACY_CONFIG_KEY);
            if (StringUtils.isBlank(raw)) {
                return null;
            }
            return JSON.parseObject(raw, ThresholdBundle.class);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isBlankMetric(MetricThreshold m) {
        if (m == null) return true;
        return m.getMaxSystolic() == null && m.getMaxDiastolic() == null
                && m.getMinSystolic() == null && m.getMinDiastolic() == null
                && m.getMaxValue() == null && m.getMinValue() == null;
    }

    private static ThresholdBundle mergeWithDefaults(ThresholdBundle bundle, ThresholdBundle fallback) {
        if (bundle.getBloodPressure() == null) bundle.setBloodPressure(fallback.getBloodPressure());
        if (bundle.getBloodSugar() == null) bundle.setBloodSugar(fallback.getBloodSugar());
        if (bundle.getHeartRate() == null) bundle.setHeartRate(fallback.getHeartRate());
        if (bundle.getSleep() == null) bundle.setSleep(fallback.getSleep());
        return bundle;
    }

    /** 将配置转为 AlertRule，供现有评估器复用 */
    public static List<AlertRule> toAlertRules(ThresholdBundle bundle) {
        if (bundle == null) {
            bundle = defaults();
        }
        List<AlertRule> rules = new ArrayList<>();
        MetricThreshold bp = bundle.getBloodPressure();
        if (bp != null) {
            if (bp.getMaxSystolic() != null || bp.getMaxDiastolic() != null) {
                rules.add(bpRule("AR_BP_HIGH_CFG", nz(bp.getHighLabel(), "血压偏高预警"),
                        null, null, bp.getMaxSystolic(), bp.getMaxDiastolic(), 2));
            }
            if (bp.getMinSystolic() != null || bp.getMinDiastolic() != null) {
                rules.add(bpRule("AR_BP_LOW_CFG", nz(bp.getLowLabel(), "血压偏低预警"),
                        bp.getMinSystolic(), bp.getMinDiastolic(), null, null, 1));
            }
        }
        MetricThreshold bs = bundle.getBloodSugar();
        if (bs != null) {
            if (bs.getMaxValue() != null) {
                rules.add(valueRule("AR_BS_HIGH_CFG", nz(bs.getHighLabel(), "血糖偏高预警"),
                        "blood_sugar", null, bs.getMaxValue(), 2));
            }
            if (bs.getMinValue() != null) {
                rules.add(valueRule("AR_BS_LOW_CFG", nz(bs.getLowLabel(), "血糖偏低预警"),
                        "blood_sugar", bs.getMinValue(), null, 1));
            }
        }
        MetricThreshold hr = bundle.getHeartRate();
        if (hr != null) {
            if (hr.getMaxValue() != null) {
                rules.add(valueRule("AR_HR_HIGH_CFG", nz(hr.getHighLabel(), "心率偏快预警"),
                        "heart_rate", null, hr.getMaxValue(), 1));
            }
            if (hr.getMinValue() != null) {
                rules.add(valueRule("AR_HR_LOW_CFG", nz(hr.getLowLabel(), "心率偏慢预警"),
                        "heart_rate", hr.getMinValue(), null, 1));
            }
        }
        MetricThreshold sleep = bundle.getSleep();
        if (sleep != null) {
            if (sleep.getMaxValue() != null) {
                rules.add(valueRule("AR_SLEEP_HIGH_CFG", nz(sleep.getHighLabel(), "睡眠过长预警"),
                        "sleep", null, sleep.getMaxValue(), 1));
            }
            if (sleep.getMinValue() != null) {
                rules.add(valueRule("AR_SLEEP_LOW_CFG", nz(sleep.getLowLabel(), "睡眠不足预警"),
                        "sleep", sleep.getMinValue(), null, 1));
            }
        }
        return rules;
    }

    public static JSONObject toPublicJson(ThresholdBundle bundle) {
        if (bundle == null) {
            bundle = defaults();
        }
        return (JSONObject) JSON.toJSON(bundle);
    }

    public static ThresholdBundle defaults() {
        ThresholdBundle bundle = new ThresholdBundle();
        MetricThreshold bp = new MetricThreshold();
        bp.setMaxSystolic(140);
        bp.setMaxDiastolic(90);
        bp.setMinSystolic(90);
        bp.setMinDiastolic(60);
        bp.setHighLabel("血压偏高预警");
        bp.setLowLabel("血压偏低预警");
        bundle.setBloodPressure(bp);

        MetricThreshold bs = new MetricThreshold();
        bs.setMaxValue(new BigDecimal("7.0"));
        bs.setMinValue(new BigDecimal("3.9"));
        bs.setHighLabel("血糖偏高预警");
        bs.setLowLabel("血糖偏低预警");
        bundle.setBloodSugar(bs);

        MetricThreshold hr = new MetricThreshold();
        hr.setMaxValue(new BigDecimal("100"));
        hr.setMinValue(new BigDecimal("60"));
        hr.setHighLabel("心率偏快预警");
        hr.setLowLabel("心率偏慢预警");
        bundle.setHeartRate(hr);

        MetricThreshold sleep = new MetricThreshold();
        sleep.setMinValue(new BigDecimal("5.0"));
        sleep.setHighLabel("睡眠过长预警");
        sleep.setLowLabel("睡眠不足预警");
        bundle.setSleep(sleep);
        return bundle;
    }

    private static AlertRule bpRule(String code, String name,
                                    Integer minSys, Integer minDia,
                                    Integer maxSys, Integer maxDia,
                                    int level) {
        AlertRule rule = new AlertRule();
        rule.setRuleCode(code);
        rule.setRuleName(name);
        rule.setMetricType("blood_pressure");
        rule.setMinSystolic(minSys);
        rule.setMinDiastolic(minDia);
        rule.setMaxSystolic(maxSys);
        rule.setMaxDiastolic(maxDia);
        rule.setAlertLevel(level);
        rule.setStatus(1);
        return rule;
    }

    private static AlertRule valueRule(String code, String name, String metric,
                                       BigDecimal min, BigDecimal max, int level) {
        AlertRule rule = new AlertRule();
        rule.setRuleCode(code);
        rule.setRuleName(name);
        rule.setMetricType(metric);
        rule.setMinValue(min);
        rule.setMaxValue(max);
        rule.setAlertLevel(level);
        rule.setStatus(1);
        return rule;
    }

    private static String nz(String v, String dft) {
        return StringUtils.isNotBlank(v) ? v : dft;
    }

    @Data
    public static class ThresholdBundle {
        private MetricThreshold bloodPressure;
        private MetricThreshold bloodSugar;
        private MetricThreshold heartRate;
        private MetricThreshold sleep;

        public MetricThreshold byType(String metricType) {
            if ("blood_pressure".equals(metricType)) return bloodPressure;
            if ("blood_sugar".equals(metricType)) return bloodSugar;
            if ("heart_rate".equals(metricType)) return heartRate;
            if ("sleep".equals(metricType)) return sleep;
            return null;
        }
    }

    @Data
    public static class MetricThreshold {
        private Integer maxSystolic;
        private Integer maxDiastolic;
        private Integer minSystolic;
        private Integer minDiastolic;
        private BigDecimal maxValue;
        private BigDecimal minValue;
        private String highLabel;
        private String lowLabel;
    }
}
