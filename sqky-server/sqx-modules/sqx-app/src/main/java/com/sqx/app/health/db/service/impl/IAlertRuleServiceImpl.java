package com.sqx.app.health.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.health.db.mapper.AlertRuleMapper;
import com.sqx.app.health.db.service.IAlertRuleService;
import com.sqx.app.health.domain.entity.AlertRule;
import org.springframework.stereotype.Service;

@Service
public class IAlertRuleServiceImpl extends ServiceImpl<AlertRuleMapper, AlertRule> implements IAlertRuleService {
}
