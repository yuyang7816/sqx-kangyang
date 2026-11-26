package com.sqx.app.health.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.health.db.mapper.RelativeBindingMapper;
import com.sqx.app.health.db.service.IRelativeBindingService;
import com.sqx.app.health.domain.entity.RelativeBinding;
import org.springframework.stereotype.Service;

@Service
public class IRelativeBindingServiceImpl extends ServiceImpl<RelativeBindingMapper, RelativeBinding> implements IRelativeBindingService {
}
