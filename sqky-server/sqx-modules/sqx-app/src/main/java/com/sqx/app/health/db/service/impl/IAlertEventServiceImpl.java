package com.sqx.app.health.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.health.db.mapper.AlertEventMapper;
import com.sqx.app.health.db.service.IAlertEventService;
import com.sqx.app.health.domain.entity.AlertEvent;
import org.springframework.stereotype.Service;

@Service
public class IAlertEventServiceImpl extends ServiceImpl<AlertEventMapper, AlertEvent> implements IAlertEventService {
}
