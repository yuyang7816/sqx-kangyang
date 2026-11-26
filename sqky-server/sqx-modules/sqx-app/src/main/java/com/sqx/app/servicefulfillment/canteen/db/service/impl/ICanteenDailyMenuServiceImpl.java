package com.sqx.app.servicefulfillment.canteen.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.servicefulfillment.canteen.db.mapper.CanteenDailyMenuMapper;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenDailyMenuService;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenDailyMenu;
import org.springframework.stereotype.Service;

@Service
public class ICanteenDailyMenuServiceImpl extends ServiceImpl<CanteenDailyMenuMapper, CanteenDailyMenu>
        implements ICanteenDailyMenuService {
}
