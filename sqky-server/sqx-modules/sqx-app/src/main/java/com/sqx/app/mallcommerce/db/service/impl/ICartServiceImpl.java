package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.CartMapper;
import com.sqx.app.mallcommerce.db.service.ICartService;
import com.sqx.app.mallcommerce.domain.entity.Cart;
import org.springframework.stereotype.Service;

@Service
public class ICartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {
}
