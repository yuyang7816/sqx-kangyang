package com.sqx.app.base.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.RealnameAuditBO;
import com.sqx.app.base.user.domain.bo.UpsertStaffBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.facade.domain.vo.DistributionTeamMemberVo;
import com.sqx.app.facade.domain.vo.DistributionTeamSummaryVo;
import com.sqx.app.facade.service.DistributionFacadeService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author chengming
 * @since 2025/4/24
 */
@Tag(name = "管理端-用户", description = "管理端-用户")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/user")
public class AdminUserController {

    @Resource
    private UserService userService;
    @Resource
    private DistributionFacadeService distributionFacadeService;

    @Operation(summary = "用户列表")
    @PostMapping("list")
    public Result<Page<UserEntity>> list(@RequestBody @Validated ListUserBO listUserBO) {
        Page<UserEntity> userEntityList = userService.list(listUserBO);
        return Result.success(userEntityList);
    }

    @Operation(summary = "用户信息")
    @GetMapping("info")
    public Result<UserVo> info(@NotNull(message = "用户id不能为空") Long userId) {
        return userService.info(userId);
    }

    @Operation(summary = "修改用户信息")
    @PostMapping("update")
    public Result<Page<UserEntity>> update(@RequestBody @Validated UpdateUserBO updateUserBO) {
        userService.update(updateUserBO);
        return Result.success();
    }

    @Operation(summary = "删除用户信息")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated DeleteUserBO deleteUserBO) {
        userService.delete(deleteUserBO);
        return Result.success();
    }

    @Operation(summary = "上门员账号列表（派单下拉，可按社区过滤）")
    @GetMapping("staffList")
    public Result<java.util.List<UserEntity>> staffList(
            @RequestParam(required = false) Long communityId) {
        return Result.success(userService.listStaff(communityId));
    }

    @Operation(summary = "按手机号+社区添加/升级为员工")
    @PostMapping("upsertStaff")
    public Result<UserEntity> upsertStaff(@RequestBody @Validated UpsertStaffBO bo) {
        return Result.success(userService.upsertStaff(bo));
    }

    @Operation(summary = "实名认证审核")
    @PostMapping("realnameAudit")
    public Result<Void> realnameAudit(@RequestBody @Validated RealnameAuditBO realnameAuditBO) {
        userService.auditRealname(realnameAuditBO);
        return Result.success();
    }

    @Operation(summary = "用户分销团队概览（只读）")
    @GetMapping("distribution/teamSummary")
    public Result<DistributionTeamSummaryVo> teamSummary(@NotNull(message = "用户id不能为空") Long userId) {
        return Result.success(distributionFacadeService.teamSummary(userId));
    }

    @Operation(summary = "用户分销团队成员分页（只读）")
    @PostMapping("distribution/teamMembers")
    public Result<AppPageVo<DistributionTeamMemberVo>> teamMembers(@RequestBody Map<String, Object> body) {
        Long userId = requireUserId(body.get("userId"));
        Integer level = body.get("level") != null ? Integer.valueOf(String.valueOf(body.get("level"))) : null;
        Integer page = body.get("page") != null ? Integer.valueOf(String.valueOf(body.get("page"))) : 1;
        Integer limit = body.get("limit") != null ? Integer.valueOf(String.valueOf(body.get("limit"))) : 10;
        return Result.success(distributionFacadeService.teamMembers(userId, level, page, limit));
    }

    private static Long requireUserId(Object raw) {
        if (raw == null || String.valueOf(raw).trim().isEmpty()) {
            throw new BizException("用户id不能为空");
        }
        return Long.valueOf(String.valueOf(raw));
    }
}
