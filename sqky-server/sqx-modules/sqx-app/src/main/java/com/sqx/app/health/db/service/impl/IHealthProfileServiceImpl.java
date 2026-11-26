package com.sqx.app.health.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.health.db.mapper.HealthProfileMapper;
import com.sqx.app.health.db.service.IHealthProfileService;
import com.sqx.app.health.domain.entity.HealthProfile;
import org.springframework.stereotype.Service;

@Service
public class IHealthProfileServiceImpl extends ServiceImpl<HealthProfileMapper, HealthProfile> implements IHealthProfileService {
}
