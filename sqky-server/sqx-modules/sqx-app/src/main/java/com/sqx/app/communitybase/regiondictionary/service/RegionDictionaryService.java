package com.sqx.app.communitybase.regiondictionary.service;

import com.sqx.app.communitybase.regiondictionary.domain.vo.RegionNodeVo;

import java.util.List;

/**
 * 省市区字典服务
 */
public interface RegionDictionaryService {

    List<RegionNodeVo> tree();
}
