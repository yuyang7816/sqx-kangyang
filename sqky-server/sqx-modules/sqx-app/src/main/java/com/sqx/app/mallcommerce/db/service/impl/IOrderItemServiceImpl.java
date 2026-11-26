package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.OrderItemMapper;
import com.sqx.app.mallcommerce.db.service.IOrderItemService;
import com.sqx.app.mallcommerce.domain.entity.OrderItem;
import org.springframework.stereotype.Service;

@Service
public class IOrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements IOrderItemService {
}
