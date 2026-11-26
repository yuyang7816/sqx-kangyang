package com.sqx.app.marketing.groupbuy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.marketing.groupbuy.domain.bo.*;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyDetailVo;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyListVo;
import com.sqx.app.marketing.groupbuy.service.GroupBuyService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-拼团活动", description = "管理端 /admin/groupbuy/*")
@RestController
@RequestMapping("/admin/groupbuy")
public class AdminGroupBuyController {

    @Resource
    private GroupBuyService groupBuyService;

    @Operation(summary = "新增拼团活动")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated GroupBuySaveBo bo) {
        groupBuyService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "拼团活动分页")
    @PostMapping("page")
    public Result<IPage<GroupBuyListVo>> page(@RequestBody @Validated GroupBuyPageBo bo) {
        return Result.success(groupBuyService.adminPage(bo));
    }

    @Operation(summary = "拼团活动详情")
    @PostMapping("info")
    public Result<GroupBuyDetailVo> info(@RequestBody @Validated GroupBuyInfoBo bo) {
        return Result.success(groupBuyService.adminInfo(bo));
    }

    @Operation(summary = "更新拼团活动")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated GroupBuyUpdateBo bo) {
        groupBuyService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除拼团活动")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated GroupBuyInfoBo bo) {
        groupBuyService.delete(bo);
        return Result.success();
    }

    @Operation(summary = "解散拼团并退款")
    @PostMapping("dissolve")
    public Result<Void> dissolve(@RequestBody @Validated GroupBuyInfoBo bo) {
        groupBuyService.dissolve(bo);
        return Result.success();
    }
}
