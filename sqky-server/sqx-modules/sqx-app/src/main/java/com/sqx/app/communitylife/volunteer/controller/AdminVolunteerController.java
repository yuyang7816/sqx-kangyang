package com.sqx.app.communitylife.volunteer.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.volunteer.domain.bo.*;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerActivityVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerApplyVo;
import com.sqx.app.communitylife.volunteer.service.VolunteerService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-志愿活动", description = "管理端 /admin/volunteer/*")
@RestController
@RequestMapping("/admin/volunteer")
public class AdminVolunteerController {

    @Resource
    private VolunteerService volunteerService;

    @Operation(summary = "新增志愿活动")
    @PostMapping("activity/save")
    public Result<Void> save(@RequestBody @Validated VolunteerActivitySaveBo bo) {
        volunteerService.saveActivity(bo);
        return Result.success();
    }

    @Operation(summary = "更新志愿活动")
    @PostMapping("activity/update")
    public Result<Void> update(@RequestBody @Validated VolunteerActivityUpdateBo bo) {
        volunteerService.updateActivity(bo);
        return Result.success();
    }

    @Operation(summary = "志愿活动分页")
    @PostMapping("activity/page")
    public Result<IPage<VolunteerActivityVo>> page(@RequestBody @Validated VolunteerActivityPageBo bo) {
        return Result.success(volunteerService.adminActivityPage(bo));
    }

    @Operation(summary = "志愿活动详情")
    @PostMapping("activity/info")
    public Result<VolunteerActivityVo> info(@RequestBody @Validated VolunteerActivityInfoBo bo) {
        return Result.success(volunteerService.adminActivityInfo(bo));
    }

    @Operation(summary = "删除志愿活动")
    @PostMapping("activity/delete")
    public Result<Void> delete(@RequestBody @Validated VolunteerActivityInfoBo bo) {
        volunteerService.deleteActivity(bo);
        return Result.success();
    }

    @Operation(summary = "结束志愿活动")
    @PostMapping("activity/end")
    public Result<Void> end(@RequestBody @Validated VolunteerActivityInfoBo bo) {
        volunteerService.endActivity(bo);
        return Result.success();
    }

    @Operation(summary = "报名名单分页")
    @PostMapping("apply/page")
    public Result<IPage<VolunteerApplyVo>> applyPage(@RequestBody @Validated VolunteerApplyPageBo bo) {
        return Result.success(volunteerService.adminApplyPage(bo));
    }

    @Operation(summary = "签到/签退核销（同一码：首次签到开始，再次签退完成）")
    @PostMapping("checkin")
    public Result<String> checkin(@RequestBody @Validated VolunteerCheckinBo bo) {
        return Result.success(volunteerService.checkin(bo));
    }
}
