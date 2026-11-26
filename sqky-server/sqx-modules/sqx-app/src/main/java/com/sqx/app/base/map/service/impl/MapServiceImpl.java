package com.sqx.app.base.map.service.impl;

import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.domain.vo.MapPlaceVo;
import com.sqx.app.base.map.enums.MapPlatformCodeEnums;
import com.sqx.app.base.map.factory.MapFactory;
import com.sqx.app.base.map.service.MapService;
import com.sqx.app.base.map.strategy.IMapPlatformStrategy;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author chengming
 * @since 2025/7/22
 */
@Slf4j
@Service
public class MapServiceImpl implements MapService {

    private IMapPlatformStrategy resolvePlatform() {
        String mapPlatform = ConfigUtil.getConfigValueOrDefault("map_platform");
        if (StringUtils.isBlank(mapPlatform)) {
            throw new BizException("未配置地图平台 map_platform");
        }
        IMapPlatformStrategy platform = MapFactory.getInstance().getPlatform(mapPlatform);
        if (platform == null) {
            throw new BizException("未找到地图平台: " + mapPlatform);
        }
        return platform;
    }

    /**
     * 地点搜索目前仅腾讯实现完整；其它平台（天地图/高德等）自动回退腾讯。
     */
    private IMapPlatformStrategy resolvePlaceSearchPlatform() {
        String mapPlatform = ConfigUtil.getConfigValueOrDefault("map_platform");
        IMapPlatformStrategy current = null;
        if (StringUtils.isNotBlank(mapPlatform)) {
            current = MapFactory.getInstance().getPlatform(mapPlatform);
        }
        String normalized = MapFactory.normalizePlatformCode(mapPlatform);
        if (MapPlatformCodeEnums.TENCENT.getCode().equals(normalized) && current != null) {
            return current;
        }
        String tencentKey = ConfigUtil.getConfigValueOrDefault("map_tencent_key");
        IMapPlatformStrategy tencent = MapFactory.getInstance().getPlatform(MapPlatformCodeEnums.TENCENT.getCode());
        if (tencent != null && StringUtils.isNotBlank(tencentKey)) {
            if (!MapPlatformCodeEnums.TENCENT.getCode().equals(normalized)) {
                log.info("地图平台[{}]不支持地点搜索，回退使用腾讯地图", mapPlatform);
            }
            return tencent;
        }
        if (current != null) {
            return current;
        }
        throw new BizException("未配置可用的地点搜索地图（请配置 map_tencent_key，或将 map_platform 设为 tencent）");
    }

    @Override
    public AddressVo reverseGeocode(String lat, String lng) {
        return resolvePlatform().reverseGeocode(lat, lng);
    }

    @Override
    public List<MapPlaceVo> placeSuggest(String keyword, String region) {
        return resolvePlaceSearchPlatform().placeSuggest(keyword, region);
    }

    @Override
    public List<MapPlaceVo> placeNearby(String lat, String lng, String keyword, Integer radius) {
        return resolvePlaceSearchPlatform().placeNearby(lat, lng, keyword, radius);
    }
}
