package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.ProductSkuMapper;
import com.sqx.app.mallcommerce.db.service.IProductSkuService;
import com.sqx.app.mallcommerce.domain.entity.ProductSku;
import org.springframework.stereotype.Service;

@Service
public class IProductSkuServiceImpl extends ServiceImpl<ProductSkuMapper, ProductSku> implements IProductSkuService {
}
