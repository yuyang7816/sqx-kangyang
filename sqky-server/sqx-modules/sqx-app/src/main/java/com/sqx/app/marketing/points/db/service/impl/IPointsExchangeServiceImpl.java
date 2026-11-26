package com.sqx.app.marketing.points.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.points.db.mapper.PointsExchangeMapper;
import com.sqx.app.marketing.points.db.service.IPointsExchangeService;
import com.sqx.app.marketing.points.domain.entity.PointsExchange;
import org.springframework.stereotype.Service;

@Service
public class IPointsExchangeServiceImpl extends ServiceImpl<PointsExchangeMapper, PointsExchange> implements IPointsExchangeService {
}
