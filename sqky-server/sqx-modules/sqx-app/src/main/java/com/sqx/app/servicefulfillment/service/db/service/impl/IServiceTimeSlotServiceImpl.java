package com.sqx.app.servicefulfillment.service.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.servicefulfillment.service.db.mapper.ServiceTimeSlotMapper;
import com.sqx.app.servicefulfillment.service.db.service.IServiceTimeSlotService;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceTimeSlot;
import org.springframework.stereotype.Service;

@Service
public class IServiceTimeSlotServiceImpl extends ServiceImpl<ServiceTimeSlotMapper, ServiceTimeSlot> implements IServiceTimeSlotService {
}
