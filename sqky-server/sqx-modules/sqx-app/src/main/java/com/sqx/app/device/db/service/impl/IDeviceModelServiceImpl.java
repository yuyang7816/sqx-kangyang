package com.sqx.app.device.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.device.db.mapper.DeviceModelMapper;
import com.sqx.app.device.db.service.IDeviceModelService;
import com.sqx.app.device.domain.entity.DeviceModel;
import org.springframework.stereotype.Service;

@Service
public class IDeviceModelServiceImpl extends ServiceImpl<DeviceModelMapper, DeviceModel> implements IDeviceModelService {
}
