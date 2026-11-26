package com.sqx.app.servicefulfillment.canteen.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.servicefulfillment.canteen.db.mapper.CanteenDishMapper;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenDishService;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenDish;
import org.springframework.stereotype.Service;

@Service
public class ICanteenDishServiceImpl extends ServiceImpl<CanteenDishMapper, CanteenDish> implements ICanteenDishService {
}
