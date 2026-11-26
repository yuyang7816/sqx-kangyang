package com.sqx.app.facade.controller;

import com.sqx.app.base.auth.domain.bo.PhoneCodeLoginBO;
import com.sqx.app.base.auth.domain.vo.LoginVO;
import com.sqx.app.base.auth.service.AppAuthService;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.domain.bo.AppUpdateProfileBO;
import com.sqx.app.base.user.domain.bo.RealnameSubmitBO;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.base.verifyCode.domain.bo.SendPhoneCodeBO;
import com.sqx.app.base.verifyCode.domain.entity.VerifyCode;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.facade.domain.bo.FacadePhoneLoginBO;
import com.sqx.app.facade.domain.bo.FacadeSendSmsBO;
import com.sqx.app.facade.domain.bo.FacadeWxLoginBO;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * UniApp 用户 API Facade（别名路由，原 /app/base/* 路径保持可用）
 */
@Tag(name = "Facade-用户", description = "UniApp /app/user/* 别名")
@RestController
@RequestMapping("/app/user")
public class UserFacadeController {

    @Resource
    private AppAuthService appAuthService;
    @Resource
    private VerifyCodeService verifyCodeService;
    @Resource
    private UserService userService;

    @Operation(summary = "发送短信验证码")
    @PostMapping("sendSms")
    public Result<VerifyCode> sendSms(@RequestBody FacadeSendSmsBO bo) {
        SendPhoneCodeBO sendBo = new SendPhoneCodeBO();
        sendBo.setPhone(bo.getPhone());
        sendBo.setBizCode(StringUtils.defaultIfBlank(bo.getBizCode(), "common"));
        VerifyCode verifyCode = verifyCodeService.sendPhoneCode(sendBo.getPhone(), sendBo.getBizCode());
        return Result.success(verifyCode);
    }

    @Operation(summary = "手机号验证码登录")
    @PostMapping("loginByPhone")
    public Result<LoginVO> loginByPhone(@RequestBody FacadePhoneLoginBO bo) {
        PhoneCodeLoginBO loginBO = new PhoneCodeLoginBO();
        loginBO.setPhoneNo(bo.getPhone());
        loginBO.setVerifyCode(bo.getCode());
        String invite = StringUtils.defaultIfBlank(bo.getSuperiorInvitationCode(), bo.getInvitationCode());
        loginBO.setSuperiorInvitationCode(StringUtils.trimToNull(invite));
        return appAuthService.phoneCodeLogin(loginBO);
    }

    @Operation(summary = "微信登录")
    @PostMapping("wxLogin")
    public Result<?> wxLoginPost(@RequestBody FacadeWxLoginBO bo) {
        return appAuthService.wxLogin(bo.getCode());
    }

    @Operation(summary = "微信登录(GET兼容)")
    @GetMapping("wxLogin")
    public Result<?> wxLoginGet(String code) {
        return appAuthService.wxLogin(code);
    }

    @Login
    @Operation(summary = "获取用户信息（含社区）")
    @GetMapping("info")
    public Result<UserVo> info(@RequestAttribute Long userId) {
        return userService.info(userId);
    }

    @Login
    @Operation(summary = "修改个人资料")
    @PostMapping("update")
    public Result<Void> update(@RequestAttribute Long userId,
                               @RequestBody @Validated AppUpdateProfileBO bo) {
        userService.updateProfile(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "提交实名认证")
    @PostMapping("realname")
    public Result<Void> realname(@RequestAttribute Long userId,
                                 @RequestBody @Validated RealnameSubmitBO bo) {
        userService.submitRealname(userId, bo);
        return Result.success();
    }
}
