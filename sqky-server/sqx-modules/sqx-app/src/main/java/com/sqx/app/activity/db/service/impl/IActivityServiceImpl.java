package com.sqx.app.activity.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.activity.db.mapper.ActivityMapper;
import com.sqx.app.activity.db.service.IActivityService;
import com.sqx.app.activity.domain.entity.Activity;
import org.springframework.stereotype.Service;

@Service
public class IActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
}
