package com.sqx.app.base.map.service;


import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.domain.vo.MapPlaceVo;

import java.util.List;

/**
 * @author chengming
 * @since 2025/7/22
 */
public interface MapService {
    AddressVo reverseGeocode(String lat, String lng);

    List<MapPlaceVo> placeSuggest(String keyword, String region);

    List<MapPlaceVo> placeNearby(String lat, String lng, String keyword, Integer radius);
}
