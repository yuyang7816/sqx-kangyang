package com.sqx.app.marketing.points.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.points.db.mapper.PointsLogMapper;
import com.sqx.app.marketing.points.db.service.IPointsLogService;
import com.sqx.app.marketing.points.domain.entity.PointsLog;
import org.springframework.stereotype.Service;

@Service
public class IPointsLogServiceImpl extends ServiceImpl<PointsLogMapper, PointsLog> implements IPointsLogService {
}
