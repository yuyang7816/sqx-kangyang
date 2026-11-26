package com.sqx.app.activity.controller;

import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.activity.domain.vo.HotActivityVo;
import com.sqx.app.activity.service.ActivityService;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-社区活动", description = "UniApp /app/activity/*")
@RestController
@RequestMapping("/app/activity")
public class AppActivityController {

    @Resource
    private ActivityService activityService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "活动列表")
    @GetMapping("list")
    public Result<AppPageVo<ActivityVo>> list(@RequestParam(required = false) String type,
                                                 @RequestParam(required = false) String timeRange,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer limit,
                                                 @RequestParam(required = false) Long communityId,
                                                 @RequestAttribute(required = false) Long userId) {
        return Result.success(activityService.appList(type, timeRange, page, limit, userId, resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "活动详情")
    @GetMapping("detail")
    public Result<ActivityVo> detail(@RequestParam Long id,
                                     @RequestAttribute(required = false) Long userId) {
        return Result.success(activityService.appDetail(id, userId));
    }

    @Login
    @Operation(summary = "活动报名")
    @PostMapping("register")
    public Result<Void> register(@RequestAttribute Long userId, @RequestBody Map<String, Long> body) {
        activityService.register(body.get("id"), userId);
        return Result.success();
    }

    @Login
    @Operation(summary = "我的报名")
    @GetMapping("mine")
    public Result<AppPageVo<ActivityVo>> mine(@RequestAttribute Long userId,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(activityService.mine(userId, page, limit));
    }

    @Operation(summary = "热门活动")
    @GetMapping("hot")
    public Result<List<HotActivityVo>> hot(@RequestParam(required = false) Long communityId,
                                           @RequestAttribute(required = false) Long userId) {
        return Result.success(activityService.hotList(resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "活动类型（平台字典「活动类型」）")
    @GetMapping("types")
    public Result<List<DictItemVo>> types() {
        return Result.success(activityService.types());
    }

    /** 显式传入优先；否则取用户绑定社区；未绑定返回 null（列表为空） */
    private Long resolveCommunityId(Long communityId, Long userId) {
        if (communityId != null) {
            return communityId;
        }
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }
}
