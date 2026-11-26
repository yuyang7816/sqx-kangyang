package com.sqx.app.communitybase.community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.communitybase.community.domain.bo.CommunityInfoBo;
import com.sqx.app.communitybase.community.domain.bo.CommunityPageBo;
import com.sqx.app.communitybase.community.domain.bo.CommunitySaveBo;
import com.sqx.app.communitybase.community.domain.bo.CommunityUpdateBo;
import com.sqx.app.communitybase.community.domain.vo.CommunityVo;
import com.sqx.app.communitybase.community.service.CommunityService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-社区", description = "管理端-社区")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/community")
public class AdminCommunityController {

    @Resource
    private CommunityService communityService;

    @Operation(summary = "新增社区")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated CommunitySaveBo bo) {
        communityService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "社区分页列表")
    @PostMapping("page")
    public Result<IPage<CommunityVo>> page(@RequestBody @Validated CommunityPageBo bo) {
        return Result.success(communityService.pageInfo(bo));
    }

    @Operation(summary = "社区详情")
    @PostMapping("info")
    public Result<CommunityVo> info(@RequestBody @Validated CommunityInfoBo bo) {
        return Result.success(communityService.info(bo));
    }

    @Operation(summary = "更新社区")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated CommunityUpdateBo bo) {
        communityService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除社区")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated CommunityInfoBo bo) {
        communityService.delete(bo);
        return Result.success();
    }
}
