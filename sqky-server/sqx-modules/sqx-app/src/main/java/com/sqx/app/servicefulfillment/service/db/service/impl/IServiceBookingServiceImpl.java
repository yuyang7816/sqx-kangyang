package com.sqx.app.servicefulfillment.service.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.servicefulfillment.service.db.mapper.ServiceBookingMapper;
import com.sqx.app.servicefulfillment.service.db.service.IServiceBookingService;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceBooking;
import org.springframework.stereotype.Service;

@Service
public class IServiceBookingServiceImpl extends ServiceImpl<ServiceBookingMapper, ServiceBooking> implements IServiceBookingService {
}
