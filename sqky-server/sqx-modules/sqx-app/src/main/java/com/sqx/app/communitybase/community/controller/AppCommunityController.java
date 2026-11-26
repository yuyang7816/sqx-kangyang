package com.sqx.app.communitybase.community.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.domain.bo.BindCommunityBO;
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.communitybase.building.domain.vo.BuildingVo;
import com.sqx.app.communitybase.building.service.BuildingService;
import com.sqx.app.communitybase.community.domain.bo.CommunityInfoBo;
import com.sqx.app.communitybase.community.domain.vo.CommunityOverviewVo;
import com.sqx.app.communitybase.community.domain.vo.CommunityVo;
import com.sqx.app.communitybase.community.service.CommunityOverviewService;
import com.sqx.app.communitybase.community.service.CommunityService;
import com.sqx.app.communitybase.room.domain.vo.RoomVo;
import com.sqx.app.communitybase.room.service.RoomService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-社区", description = "用户端-社区基础")
@RestController
@RequestMapping("/app/community")
public class AppCommunityController {

    @Resource
    private CommunityService communityService;
    @Resource
    private BuildingService buildingService;
    @Resource
    private RoomService roomService;
    @Resource
    private UserService userService;
    @Resource
    private CommunityOverviewService communityOverviewService;

    @Operation(summary = "社区 Tab 聚合（Banner/活动/邻里/资讯/公告）")
    @GetMapping("overview")
    public Result<CommunityOverviewVo> overview(@RequestAttribute(required = false) Long userId,
                                                 @RequestParam(required = false) Long communityId) {
        return Result.success(communityOverviewService.overview(userId, communityId));
    }

    @Operation(summary = "可选社区列表（传 latitude/longitude 时返回距当前位置距离并就近排序）")
    @GetMapping("list")
    public Result<List<CommunityVo>> list(@RequestParam(required = false) Double latitude,
                                          @RequestParam(required = false) Double longitude) {
        return Result.success(communityService.listEnabled(latitude, longitude));
    }

    @Login
    @Operation(summary = "社区详情含距离（需登录并传用户当前经纬度）")
    @GetMapping("info")
    public Result<CommunityVo> info(@RequestParam Long id,
                                    @RequestParam Double latitude,
                                    @RequestParam Double longitude) {
        CommunityInfoBo bo = new CommunityInfoBo();
        bo.setId(id);
        return Result.success(communityService.infoWithDistance(bo, latitude, longitude));
    }

    @Operation(summary = "社区下楼栋列表")
    @GetMapping("buildings")
    public Result<List<BuildingVo>> buildings(Long communityId) {
        return Result.success(buildingService.listByCommunity(communityId));
    }

    @Operation(summary = "楼栋下房间列表")
    @GetMapping("rooms")
    public Result<List<RoomVo>> rooms(Long buildingId) {
        return Result.success(roomService.listByBuilding(buildingId));
    }

    @Login
    @Operation(summary = "绑定社区/楼栋/房间")
    @PostMapping("bind")
    public Result<Void> bind(@RequestAttribute Long userId, @RequestBody @Validated BindCommunityBO bo) {
        userService.bindCommunity(userId, bo);
        return Result.success();
    }
}
