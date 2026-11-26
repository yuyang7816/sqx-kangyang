package com.sqx.app.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.health.db.service.IAlertEventService;
import com.sqx.app.health.db.service.IAlertRuleService;
import com.sqx.app.health.domain.entity.AlertEvent;
import com.sqx.app.health.domain.entity.AlertRule;
import com.sqx.app.health.domain.entity.HealthRecord;
import com.sqx.app.health.service.AlertService;
import com.sqx.app.health.service.HealthAlertEvaluator;
import com.sqx.app.health.service.HealthMetricThresholds;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.common.core.utils.GenUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertServiceImpl implements AlertService {

    @Resource
    private IAlertEventService iAlertEventService;
    @Resource
    private IAlertRuleService iAlertRuleService;
    @Resource
    private NotificationTemplateService notificationTemplateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateAndAlert(HealthRecord record) {
        List<AlertRule> rules = listEnabledRules(record.getMetricType());
        if (rules.isEmpty()) {
            rules = HealthMetricThresholds.toAlertRules(HealthMetricThresholds.defaults()).stream()
                    .filter(r -> record.getMetricType().equals(r.getMetricType()))
                    .collect(Collectors.toList());
        }
        List<AlertRule> triggered = HealthAlertEvaluator.matchTriggeredRules(
                record.getMetricType(), record.getValue(),
                record.getSystolic(), record.getDiastolic(), rules);
        if (triggered.isEmpty()) {
            return;
        }
        String triggerValue = HealthAlertEvaluator.buildTriggerValue(record);
        for (AlertRule rule : triggered) {
            AlertEvent event = new AlertEvent();
            event.setEventCode("AE" + GenUtil.genOrderNo());
            event.setUserId(record.getUserId());
            event.setRuleId(rule.getId());
            event.setRuleCode(rule.getRuleCode());
            event.setMetricType(record.getMetricType());
            event.setTriggerValue(triggerValue);
            event.setMessage(rule.getRuleName() + "：" + triggerValue);
            event.setReadStatus(0);
            iAlertEventService.save(event);
            // 仅通知本人；已取消向绑定家属推送健康预警
            notificationTemplateService.sendHealthAlert(record.getUserId(), event.getId(),
                    event.getMessage(), record.getMetricType());
        }
    }

    private List<AlertRule> listEnabledRules(String metricType) {
        return iAlertRuleService.list(new QueryWrapper<AlertRule>().lambda()
                .eq(AlertRule::getStatus, 1)
                .eq(AlertRule::getMetricType, metricType)
                .orderByAsc(AlertRule::getId));
    }
}
