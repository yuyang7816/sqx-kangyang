package com.sqx.app.communitybase.regiondictionary.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.regiondictionary.db.mapper.RegionDictMapper;
import com.sqx.app.communitybase.regiondictionary.db.service.IRegionDictService;
import com.sqx.app.communitybase.regiondictionary.domain.entity.RegionDict;
import org.springframework.stereotype.Service;

@Service
public class IRegionDictServiceImpl extends ServiceImpl<RegionDictMapper, RegionDict> implements IRegionDictService {
}
