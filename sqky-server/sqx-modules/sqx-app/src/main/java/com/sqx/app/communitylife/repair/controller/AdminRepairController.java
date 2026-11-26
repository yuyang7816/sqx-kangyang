package com.sqx.app.communitylife.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.repair.domain.bo.RepairHandleBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairOrderPageBo;
import com.sqx.app.communitylife.repair.domain.vo.RepairOrderVo;
import com.sqx.app.communitylife.repair.service.RepairService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-报修工单", description = "管理端 /admin/repair/*")
@RestController
@RequestMapping("/admin/repair")
public class AdminRepairController {

    @Resource
    private RepairService repairService;

    @Operation(summary = "报修工单分页")
    @PostMapping("page")
    public Result<IPage<RepairOrderVo>> page(@RequestBody @Validated RepairOrderPageBo bo) {
        return Result.success(repairService.adminPage(bo));
    }

    @Operation(summary = "报修工单处理")
    @PostMapping("handle")
    public Result<Void> handle(@RequestBody @Validated RepairHandleBo bo) {
        repairService.handle(bo);
        return Result.success();
    }
}
