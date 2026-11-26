package com.sqx.app.communitylife.volunteer.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitylife.volunteer.domain.bo.VolunteerApplyBo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerActivityVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerApplyVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerStatsVo;
import com.sqx.app.communitylife.volunteer.service.VolunteerService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Tag(name = "移动端-志愿服务", description = "UniApp /app/volunteer/*")
@RestController
@RequestMapping("/app/volunteer")
public class AppVolunteerController {

    @Resource
    private VolunteerService volunteerService;
    @Resource
    private IUserService iUserService;

    @Login
    @Operation(summary = "志愿服务统计")
    @GetMapping("stats")
    public Result<VolunteerStatsVo> stats(@RequestAttribute Long userId) {
        return Result.success(volunteerService.stats(userId));
    }

    @Operation(summary = "志愿活动列表（本社区 + 平台级；未绑定社区返回空）")
    @GetMapping("activities")
    public Result<AppPageVo<VolunteerActivityVo>> activities(@RequestParam(defaultValue = "1") Integer page,
                                                              @RequestParam(defaultValue = "10") Integer limit,
                                                              @RequestParam(required = false) Long communityId,
                                                              @RequestAttribute(required = false) Long userId) {
        return Result.success(volunteerService.appActivities(page, limit, userId, resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "志愿活动详情")
    @GetMapping("detail")
    public Result<VolunteerActivityVo> detail(@RequestParam String activityCode,
                                               @RequestAttribute(required = false) Long userId) {
        return Result.success(volunteerService.appDetail(activityCode, userId));
    }

    @Login
    @Operation(summary = "志愿活动报名")
    @PostMapping("apply")
    public Result<Map<String, String>> apply(@RequestAttribute Long userId,
                                              @RequestBody @Validated VolunteerApplyBo bo) {
        String checkinCode = volunteerService.apply(bo, userId);
        Map<String, String> data = new HashMap<>();
        data.put("checkinCode", checkinCode);
        return Result.success(data);
    }

    @Login
    @Operation(summary = "我的志愿记录")
    @GetMapping("myRecords")
    public Result<AppPageVo<VolunteerApplyVo>> myRecords(@RequestAttribute Long userId,
                                                          @RequestParam(defaultValue = "1") Integer page,
                                                          @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(volunteerService.myRecords(userId, page, limit));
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
