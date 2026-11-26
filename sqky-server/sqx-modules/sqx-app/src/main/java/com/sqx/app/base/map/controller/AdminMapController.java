package com.sqx.app.base.map.controller;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.domain.vo.MapPlaceVo;
import com.sqx.app.base.map.service.MapService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 管理端地图能力（地点搜索 / 附近地点 / 逆地理编码）
 */
@Tag(name = "管理端-地图")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/map")
public class AdminMapController {

    @Resource
    private MapService mapService;

    @Operation(summary = "地点关键字搜索（选点后回填地址与经纬度）")
    @GetMapping("placeSuggest")
    public Result<List<MapPlaceVo>> placeSuggest(@RequestParam String keyword,
                                                 @RequestParam(required = false) String region) {
        return Result.success(mapService.placeSuggest(keyword, region));
    }

    @Operation(summary = "附近地点搜索（地图中心周边 POI）")
    @GetMapping("placeNearby")
    public Result<List<MapPlaceVo>> placeNearby(@RequestParam String lat,
                                               @RequestParam String lng,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Integer radius) {
        return Result.success(mapService.placeNearby(lat, lng, keyword, radius));
    }

    @Operation(summary = "反向地理编码（根据经纬度获取地址信息）")
    @GetMapping("reverseGeocode")
    public Result<AddressVo> reverseGeocode(@RequestParam String lat, @RequestParam String lng) {
        return Result.success(mapService.reverseGeocode(lat, lng));
    }
}
