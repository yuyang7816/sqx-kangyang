package com.sqx.app.servicefulfillment.canteen.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.servicefulfillment.canteen.db.mapper.CanteenOrderMapper;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenOrderService;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenOrder;
import org.springframework.stereotype.Service;

@Service
public class ICanteenOrderServiceImpl extends ServiceImpl<CanteenOrderMapper, CanteenOrder> implements ICanteenOrderService {
}
