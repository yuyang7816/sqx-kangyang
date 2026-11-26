package com.sqx.app.health.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 预警事件出参 */
@Data
public class AlertEventVo {

    private Long id;
    private String eventCode;
    private Long userId;
    private String userPhone;
    private String userName;
    private String ruleCode;
    private String metricType;
    private String triggerValue;
    private String message;
    private Integer readStatus;
    private String createTime;
}
