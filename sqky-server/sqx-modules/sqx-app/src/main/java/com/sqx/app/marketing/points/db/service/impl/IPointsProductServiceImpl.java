package com.sqx.app.marketing.points.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.marketing.points.db.mapper.PointsProductMapper;
import com.sqx.app.marketing.points.db.service.IPointsProductService;
import com.sqx.app.marketing.points.domain.entity.PointsProduct;
import org.springframework.stereotype.Service;

@Service
public class IPointsProductServiceImpl extends ServiceImpl<PointsProductMapper, PointsProduct> implements IPointsProductService {
}
