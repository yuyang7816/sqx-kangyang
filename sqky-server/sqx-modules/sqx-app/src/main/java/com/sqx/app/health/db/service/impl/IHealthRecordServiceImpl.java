package com.sqx.app.health.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.health.db.mapper.HealthRecordMapper;
import com.sqx.app.health.db.service.IHealthRecordService;
import com.sqx.app.health.domain.entity.HealthRecord;
import org.springframework.stereotype.Service;

@Service
public class IHealthRecordServiceImpl extends ServiceImpl<HealthRecordMapper, HealthRecord> implements IHealthRecordService {
}
