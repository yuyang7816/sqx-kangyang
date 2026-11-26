package com.sqx.app.communitylife.repair.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.app.communitylife.repair.domain.bo.RepairSubmitBo;
import com.sqx.app.communitylife.repair.domain.vo.RepairOrderVo;
import com.sqx.app.communitylife.repair.service.RepairService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-社区报修", description = "UniApp /app/repair/*")
@RestController
@RequestMapping("/app/repair")
public class AppRepairController {

    @Resource
    private RepairService repairService;

    @Resource
    private DictEnumService dictEnumService;

    @Operation(summary = "报修类型枚举")
    @GetMapping("types")
    public Result<List<DictItemVo>> types() {
        return Result.success(dictEnumService.repairTypes());
    }

    @Login
    @Operation(summary = "提交报修")
    @PostMapping("submit")
    public Result<Map<String, String>> submit(@RequestAttribute Long userId,
                                               @RequestBody @Validated RepairSubmitBo bo) {
        String orderNo = repairService.submit(bo, userId);
        Map<String, String> data = new HashMap<>();
        data.put("orderNo", orderNo);
        return Result.success(data);
    }

    @Login
    @Operation(summary = "我的报修列表")
    @GetMapping("list")
    public Result<AppPageVo<RepairOrderVo>> list(@RequestAttribute Long userId,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(repairService.appList(status, page, limit, userId));
    }
}
