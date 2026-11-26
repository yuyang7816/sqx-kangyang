package com.sqx.app.servicefulfillment.service.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.servicefulfillment.service.db.mapper.ServiceItemMapper;
import com.sqx.app.servicefulfillment.service.db.service.IServiceItemService;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceItem;
import org.springframework.stereotype.Service;

@Service
public class IServiceItemServiceImpl extends ServiceImpl<ServiceItemMapper, ServiceItem> implements IServiceItemService {
}
