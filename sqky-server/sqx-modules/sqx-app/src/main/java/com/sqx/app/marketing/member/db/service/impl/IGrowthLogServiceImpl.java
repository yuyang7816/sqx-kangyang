package com.sqx.app.marketing.member.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.member.db.mapper.GrowthLogMapper;
import com.sqx.app.marketing.member.db.service.IGrowthLogService;
import com.sqx.app.marketing.member.domain.entity.GrowthLog;
import org.springframework.stereotype.Service;

@Service
public class IGrowthLogServiceImpl extends ServiceImpl<GrowthLogMapper, GrowthLog> implements IGrowthLogService {
}
