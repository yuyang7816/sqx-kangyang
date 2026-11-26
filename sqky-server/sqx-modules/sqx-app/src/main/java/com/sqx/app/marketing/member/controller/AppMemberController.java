package com.sqx.app.marketing.member.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.marketing.member.domain.vo.MemberBenefitsVo;
import com.sqx.app.marketing.member.service.MemberService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "移动端-会员", description = "UniApp /app/member/*")
@RestController
@RequestMapping("/app/member")
public class AppMemberController {

    @Resource
    private MemberService memberService;

    @Login
    @Operation(summary = "会员信息聚合")
    @GetMapping("info")
    public Result<Map<String, Object>> info(@RequestAttribute Long userId) {
        return Result.success(memberService.appInfo(userId));
    }

    @Login
    @Operation(summary = "会员权益")
    @GetMapping("benefits")
    public Result<MemberBenefitsVo> benefits(@RequestAttribute Long userId) {
        return Result.success(memberService.appBenefits(userId));
    }
}
