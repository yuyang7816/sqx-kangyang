package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.LogisticsMapper;
import com.sqx.app.mallcommerce.db.service.ILogisticsService;
import com.sqx.app.mallcommerce.domain.entity.Logistics;
import org.springframework.stereotype.Service;

@Service
public class ILogisticsServiceImpl extends ServiceImpl<LogisticsMapper, Logistics> implements ILogisticsService {
}
