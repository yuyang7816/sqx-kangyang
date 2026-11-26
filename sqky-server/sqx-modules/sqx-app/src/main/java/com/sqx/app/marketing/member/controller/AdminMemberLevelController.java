package com.sqx.app.marketing.member.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.marketing.member.domain.bo.*;
import com.sqx.app.marketing.member.domain.vo.MemberLevelVo;
import com.sqx.app.marketing.member.service.MemberService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-会员等级", description = "管理端 /admin/member/level/*")
@RestController
@RequestMapping("/admin/member/level")
public class AdminMemberLevelController {

    @Resource
    private MemberService memberService;

    @Operation(summary = "新增会员等级")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated MemberLevelSaveBo bo) {
        memberService.saveLevel(bo);
        return Result.success();
    }

    @Operation(summary = "会员等级分页")
    @PostMapping("page")
    public Result<IPage<MemberLevelVo>> page(@RequestBody @Validated MemberLevelPageBo bo) {
        return Result.success(memberService.adminLevelPage(bo));
    }

    @Operation(summary = "会员等级详情")
    @PostMapping("info")
    public Result<MemberLevelVo> info(@RequestBody @Validated MemberLevelInfoBo bo) {
        return Result.success(memberService.adminLevelInfo(bo));
    }

    @Operation(summary = "更新会员等级")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated MemberLevelUpdateBo bo) {
        memberService.updateLevel(bo);
        return Result.success();
    }

    @Operation(summary = "删除会员等级")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated MemberLevelInfoBo bo) {
        memberService.deleteLevel(bo);
        return Result.success();
    }
}
