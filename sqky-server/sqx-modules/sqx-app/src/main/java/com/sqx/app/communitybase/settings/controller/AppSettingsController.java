package com.sqx.app.communitybase.settings.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.communitybase.settings.domain.bo.UserPreferenceUpdateBo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementSummaryVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsVersionVo;
import com.sqx.app.communitybase.settings.domain.vo.UserPreferenceVo;
import com.sqx.app.communitybase.settings.service.SettingsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-设置", description = "用户端-设置与偏好")
@RestController
@RequestMapping("/app/settings")
public class AppSettingsController {

    @Resource
    private SettingsService settingsService;

    @Operation(summary = "读取协议")
    @GetMapping("agreement")
    public Result<SettingsAgreementVo> agreement(@RequestParam(defaultValue = "user") String type) {
        return Result.success(settingsService.getAgreement(type));
    }

    @Operation(summary = "登录页协议文案")
    @GetMapping("agreement/summary")
    public Result<SettingsAgreementSummaryVo> agreementSummary() {
        return Result.success(settingsService.getAgreementSummary());
    }

    @Operation(summary = "App 版本信息")
    @GetMapping("version")
    public Result<SettingsVersionVo> version() {
        return Result.success(settingsService.getVersion());
    }

    @Login
    @Operation(summary = "读取用户偏好")
    @GetMapping("preference")
    public Result<UserPreferenceVo> preference(@RequestAttribute Long userId) {
        return Result.success(settingsService.getPreference(userId));
    }

    @Login
    @Operation(summary = "更新用户偏好")
    @PostMapping("preference")
    public Result<Void> updatePreference(@RequestAttribute Long userId,
                                         @RequestBody @Validated UserPreferenceUpdateBo bo) {
        settingsService.updatePreference(userId, bo);
        return Result.success();
    }
}
