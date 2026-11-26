package com.sqx.app.communitylife.repair.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitylife.repair.db.mapper.RepairOrderMapper;
import com.sqx.app.communitylife.repair.db.service.IRepairOrderService;
import com.sqx.app.communitylife.repair.domain.entity.RepairOrder;
import org.springframework.stereotype.Service;

@Service
public class IRepairOrderServiceImpl extends ServiceImpl<RepairOrderMapper, RepairOrder> implements IRepairOrderService {
}
