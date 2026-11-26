package com.sqx.app.base.map.strategy;

import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.domain.vo.MapPlaceVo;
import com.sqx.common.core.exception.BizException;

import java.util.List;

/**
 * @author chengming
 * @since 2025/8/11
 */
public interface IMapPlatformStrategy {

    /**
     * 反向地理编码（根据经纬度获取地址信息）
     * @param lat 纬度
     * @param lng 经度
     */
    AddressVo reverseGeocode(String lat, String lng);

    /**
     * 地点关键字搜索 / 输入提示
     * @param keyword 关键字
     * @param region  限定城市（可选）
     */
    default List<MapPlaceVo> placeSuggest(String keyword, String region) {
        throw new BizException("当前地图平台暂不支持地点搜索");
    }

    /**
     * 附近地点 / 周边搜索
     * @param lat     纬度
     * @param lng     经度
     * @param keyword 关键字（可空，空则周边探索）
     * @param radius  半径米
     */
    default List<MapPlaceVo> placeNearby(String lat, String lng, String keyword, Integer radius) {
        throw new BizException("当前地图平台暂不支持附近地点搜索");
    }
}
