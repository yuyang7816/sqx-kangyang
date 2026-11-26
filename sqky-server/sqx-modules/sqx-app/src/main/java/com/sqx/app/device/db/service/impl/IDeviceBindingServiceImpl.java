package com.sqx.app.device.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.device.db.mapper.DeviceBindingMapper;
import com.sqx.app.device.db.service.IDeviceBindingService;
import com.sqx.app.device.domain.entity.DeviceBinding;
import org.springframework.stereotype.Service;

@Service
public class IDeviceBindingServiceImpl extends ServiceImpl<DeviceBindingMapper, DeviceBinding> implements IDeviceBindingService {
}
