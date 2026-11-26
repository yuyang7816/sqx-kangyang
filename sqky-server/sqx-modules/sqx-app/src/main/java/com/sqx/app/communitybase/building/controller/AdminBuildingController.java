package com.sqx.app.communitybase.building.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.communitybase.building.domain.bo.BuildingInfoBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingPageBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingSaveBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingUpdateBo;
import com.sqx.app.communitybase.building.domain.vo.BuildingVo;
import com.sqx.app.communitybase.building.service.BuildingService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-楼栋", description = "管理端-楼栋")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/building")
public class AdminBuildingController {

    @Resource
    private BuildingService buildingService;

    @Operation(summary = "新增楼栋")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated BuildingSaveBo bo) {
        buildingService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "楼栋分页列表")
    @PostMapping("page")
    public Result<IPage<BuildingVo>> page(@RequestBody @Validated BuildingPageBo bo) {
        return Result.success(buildingService.pageInfo(bo));
    }

    @Operation(summary = "楼栋详情")
    @PostMapping("info")
    public Result<BuildingVo> info(@RequestBody @Validated BuildingInfoBo bo) {
        return Result.success(buildingService.info(bo));
    }

    @Operation(summary = "更新楼栋")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated BuildingUpdateBo bo) {
        buildingService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除楼栋")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated BuildingInfoBo bo) {
        buildingService.delete(bo);
        return Result.success();
    }
}
