package com.sqx.app.activity.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.activity.db.mapper.ActivityRegistrationMapper;
import com.sqx.app.activity.db.service.IActivityRegistrationService;
import com.sqx.app.activity.domain.entity.ActivityRegistration;
import org.springframework.stereotype.Service;

@Service
public class IActivityRegistrationServiceImpl extends ServiceImpl<ActivityRegistrationMapper, ActivityRegistration> implements IActivityRegistrationService {
}
