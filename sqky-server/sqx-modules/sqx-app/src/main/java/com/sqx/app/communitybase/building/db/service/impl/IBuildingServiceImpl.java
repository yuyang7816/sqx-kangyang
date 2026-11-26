package com.sqx.app.communitybase.building.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.building.db.mapper.BuildingMapper;
import com.sqx.app.communitybase.building.db.service.IBuildingService;
import com.sqx.app.communitybase.building.domain.entity.Building;
import org.springframework.stereotype.Service;

@Service
public class IBuildingServiceImpl extends ServiceImpl<BuildingMapper, Building> implements IBuildingService {
}
