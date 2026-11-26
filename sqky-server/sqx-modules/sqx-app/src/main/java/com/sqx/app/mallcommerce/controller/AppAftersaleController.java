package com.sqx.app.mallcommerce.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.app.mallcommerce.domain.bo.AftersaleSubmitBo;
import com.sqx.app.mallcommerce.domain.vo.AftersaleVo;
import com.sqx.app.mallcommerce.service.AftersaleService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Tag(name = "移动端-售后", description = "UniApp /app/aftersale/*")
@RestController
@RequestMapping("/app/aftersale")
public class AppAftersaleController {

    @Resource
    private AftersaleService aftersaleService;

    @Resource
    private DictEnumService dictEnumService;

    @Operation(summary = "售后原因")
    @GetMapping("reasons")
    public Result<List<Map<String, String>>> reasons() {
        return Result.success(aftersaleService.reasons());
    }

    @Operation(summary = "快递公司枚举")
    @GetMapping("expressCompanies")
    public Result<List<DictItemVo>> expressCompanies() {
        return Result.success(dictEnumService.expressCompanies());
    }

    @Login
    @Operation(summary = "提交售后")
    @PostMapping("submit")
    public Result<AftersaleVo> submit(@RequestAttribute Long userId, @RequestBody AftersaleSubmitBo bo) {
        return Result.success(aftersaleService.submit(userId, bo));
    }

    @Login
    @Operation(summary = "售后详情")
    @GetMapping("detail")
    public Result<AftersaleVo> detail(@RequestAttribute Long userId, @RequestParam Long id) {
        return Result.success(aftersaleService.detail(userId, id));
    }

    @Login
    @Operation(summary = "填写退货物流")
    @PostMapping("fillReturn")
    public Result<Void> fillReturn(@RequestAttribute Long userId, @RequestBody Map<String, Object> body) {
        Long id = body.get("id") == null ? null : Long.valueOf(body.get("id").toString());
        String trackNo = body.get("trackNo") == null ? null : body.get("trackNo").toString();
        String expressCompany = body.get("expressCompany") == null ? null : body.get("expressCompany").toString();
        aftersaleService.fillReturn(userId, id, trackNo, expressCompany);
        return Result.success();
    }
}
