package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.AftersaleOrderMapper;
import com.sqx.app.mallcommerce.db.service.IAftersaleOrderService;
import com.sqx.app.mallcommerce.domain.entity.AftersaleOrder;
import org.springframework.stereotype.Service;

@Service
public class IAftersaleOrderServiceImpl extends ServiceImpl<AftersaleOrderMapper, AftersaleOrder> implements IAftersaleOrderService {
}
