package com.sqx.app.health.service;

import com.sqx.app.health.domain.entity.HealthRecord;

/** 健康预警服务 */
public interface AlertService {

    /** 评估记录并触发预警 */
    void evaluateAndAlert(HealthRecord record);
}
