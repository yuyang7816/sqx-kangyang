package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.ProductMapper;
import com.sqx.app.mallcommerce.db.service.IProductService;
import com.sqx.app.mallcommerce.domain.entity.Product;
import org.springframework.stereotype.Service;

@Service
public class IProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {
}
