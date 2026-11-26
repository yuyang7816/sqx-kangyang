package com.sqx.app.base.map.strategy;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sqx.app.base.utils.SysConfigUtil;
import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.domain.vo.MapPlaceVo;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.http.OkHttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/8/11
 * <p>
 * 腾讯地图
 */
@Slf4j
public class TencentMapPlatformStrategy implements IMapPlatformStrategy {

    @Override
    public AddressVo reverseGeocode(String lat, String lng) {
        if (StringUtils.isBlank(lat) || StringUtils.isBlank(lng)) {
            throw new IllegalArgumentException("经纬度不能为空");
        }

        String api = "https://apis.map.qq.com/ws/geocoder/v1/";
        String key = requireKey();

        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("location", formatCoord(lat) + "," + formatCoord(lng));
        paramMap.put("key", key);
        paramMap.put("get_poi", "1");

        JSONObject respJson = requestJson(api, paramMap, "逆地理编码");
        JSONObject result = respJson.getJSONObject("result");
        JSONObject addressComponent = result.getJSONObject("address_component");

        AddressVo vo = new AddressVo();
        if (addressComponent != null) {
            vo.setCountry(addressComponent.getString("nation"));
            vo.setProvince(addressComponent.getString("province"));
            vo.setCity(addressComponent.getString("city"));
            vo.setDistrict(addressComponent.getString("district"));
            vo.setTown(addressComponent.getString("street"));
            vo.setRoad(addressComponent.getString("street_number"));
        }
        JSONObject formatted = result.getJSONObject("formatted_addresses");
        if (formatted != null && StringUtils.isNotBlank(formatted.getString("recommend"))) {
            vo.setAddress(formatted.getString("recommend"));
        } else if (StringUtils.isNotBlank(result.getString("address"))) {
            vo.setAddress(result.getString("address"));
        }
        return vo;
    }

    @Override
    public List<MapPlaceVo> placeSuggest(String keyword, String region) {
        if (StringUtils.isBlank(keyword)) {
            return new ArrayList<>();
        }
        String api = "https://apis.map.qq.com/ws/place/v1/suggestion";
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("keyword", keyword.trim());
        paramMap.put("key", requireKey());
        paramMap.put("page_size", "15");
        if (StringUtils.isNotBlank(region)) {
            paramMap.put("region", region.trim());
        }
        JSONObject respJson = requestJson(api, paramMap, "地点搜索");
        return parsePlaceList(respJson.getJSONArray("data"));
    }

    @Override
    public List<MapPlaceVo> placeNearby(String lat, String lng, String keyword, Integer radius) {
        if (StringUtils.isBlank(lat) || StringUtils.isBlank(lng)) {
            throw new IllegalArgumentException("经纬度不能为空");
        }
        String latFmt = formatCoord(lat);
        String lngFmt = formatCoord(lng);
        if (latFmt == null || lngFmt == null) {
            throw new BizException("经纬度格式不正确");
        }
        validateCoordRange(latFmt, lngFmt);

        String key = requireKey();

        // 有关键字：只用 suggestion（与 H5 uni.chooseLocation 同源能力，不依赖 boundary）
        if (StringUtils.isNotBlank(keyword)) {
            return placeSuggestNear(keyword.trim(), latFmt, lngFmt, key);
        }

        // 无关键字：逆地理 get_poi 拉周边兴趣点；不再调用 place/search|explore（boundary 在部分 Key 下会直接 310）
        return nearbyFromReverseGeocode(latFmt, lngFmt, key);
    }

    /** 地点输入提示，带坐标以便就近排序 */
    private List<MapPlaceVo> placeSuggestNear(String keyword, String latFmt, String lngFmt, String key) {
        String api = "https://apis.map.qq.com/ws/place/v1/suggestion";
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("keyword", keyword);
        paramMap.put("key", key);
        paramMap.put("page_size", "15");
        paramMap.put("location", latFmt + "," + lngFmt);
        paramMap.put("get_subpois", "0");
        JSONObject respJson = requestJson(api, paramMap, "地点搜索");
        return parsePlaceList(respJson.getJSONArray("data"));
    }

    /** 逆地理编码附带周边 POI（不走 place boundary） */
    private List<MapPlaceVo> nearbyFromReverseGeocode(String latFmt, String lngFmt, String key) {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("location", latFmt + "," + lngFmt);
        paramMap.put("key", key);
        paramMap.put("get_poi", "1");
        paramMap.put("poi_options", "radius=1000");

        JSONObject respJson = requestJson("https://apis.map.qq.com/ws/geocoder/v1/", paramMap, "附近地点");
        JSONObject result = respJson.getJSONObject("result");
        if (result == null) {
            return new ArrayList<>();
        }

        List<MapPlaceVo> list = parsePlaceList(result.getJSONArray("pois"));
        if (!list.isEmpty()) {
            return list;
        }

        // 无 POI 时至少回填当前点地址，避免前端空白/误报
        MapPlaceVo self = new MapPlaceVo();
        JSONObject formatted = result.getJSONObject("formatted_addresses");
        String title = formatted != null ? formatted.getString("recommend") : null;
        if (StringUtils.isBlank(title)) {
            title = result.getString("address");
        }
        if (StringUtils.isBlank(title)) {
            title = "地图选点";
        }
        self.setTitle(title);
        self.setAddress(StringUtils.defaultIfBlank(result.getString("address"), title));
        JSONObject addressComponent = result.getJSONObject("address_component");
        if (addressComponent != null) {
            self.setProvince(addressComponent.getString("province"));
            self.setCity(addressComponent.getString("city"));
            self.setDistrict(addressComponent.getString("district"));
        }
        self.setLatitude(new BigDecimal(latFmt));
        self.setLongitude(new BigDecimal(lngFmt));
        self.setDistance(0);
        list.add(self);
        return list;
    }

    private String requireKey() {
        String key = SysConfigUtil.getConfigValue("map_tencent_key");
        if (StringUtils.isBlank(key)) {
            throw new BizException("未配置腾讯地图 Key（map_tencent_key）");
        }
        return key.trim();
    }

    private JSONObject requestJson(String api, Map<String, String> paramMap, String action) {
        String resp;
        try {
            resp = OkHttpUtil.doGet(api, paramMap);
            if (StringUtils.isBlank(resp)) {
                throw new BizException("请求腾讯地图" + action + "失败: empty response");
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("请求腾讯地图" + action + "失败: " + e.getMessage(), e);
        }
        JSONObject respJson = JSON.parseObject(resp);
        Integer status = respJson.getInteger("status");
        if (!Objects.equals(0, status)) {
            throw new BizException("腾讯地图" + action + "错误: " + respJson.getString("message"));
        }
        return respJson;
    }

    private List<MapPlaceVo> parsePlaceList(JSONArray data) {
        List<MapPlaceVo> list = new ArrayList<>();
        if (data == null || data.isEmpty()) {
            return list;
        }
        for (int i = 0; i < data.size(); i++) {
            JSONObject item = data.getJSONObject(i);
            if (item == null) {
                continue;
            }
            JSONObject location = item.getJSONObject("location");
            if (location == null || location.get("lat") == null || location.get("lng") == null) {
                continue;
            }
            MapPlaceVo vo = new MapPlaceVo();
            vo.setTitle(item.getString("title"));
            vo.setAddress(item.getString("address"));
            vo.setProvince(item.getString("province"));
            vo.setCity(item.getString("city"));
            vo.setDistrict(item.getString("district"));
            vo.setLatitude(toDecimal(location.get("lat")));
            vo.setLongitude(toDecimal(location.get("lng")));
            if (item.get("_distance") != null) {
                try {
                    vo.setDistance(item.getInteger("_distance"));
                } catch (Exception ignored) {
                    // ignore parse error
                }
            }
            list.add(vo);
        }
        return list;
    }

    /** 规范经纬度：固定最多 6 位小数，避免科学计数法 / 过长小数导致 boundary 非法 */
    private static String formatCoord(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        try {
            BigDecimal bd = new BigDecimal(raw.trim());
            return bd.setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        } catch (Exception e) {
            return null;
        }
    }

    private static void validateCoordRange(String latFmt, String lngFmt) {
        try {
            double lat = Double.parseDouble(latFmt);
            double lng = Double.parseDouble(lngFmt);
            if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
                throw new BizException("经纬度超出有效范围");
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("经纬度格式不正确");
        }
    }

    private static BigDecimal toDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
