package com.sqx.app.mallcommerce.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mallcommerce.domain.bo.AftersaleAuditBo;
import com.sqx.app.mallcommerce.domain.bo.AftersaleConfirmRefundBo;
import com.sqx.app.mallcommerce.domain.bo.admin.AftersalePageBo;
import com.sqx.app.mallcommerce.domain.vo.admin.AdminAftersaleListVo;
import com.sqx.app.mallcommerce.service.AftersaleService;
import com.sqx.app.mallcommerce.service.MallAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-售后", description = "管理端 /admin/aftersale/*")
@RestController
@RequestMapping("/admin/aftersale")
public class AdminAftersaleController {

    @Resource
    private AftersaleService aftersaleService;
    @Resource
    private MallAdminService mallAdminService;

    @Operation(summary = "售后分页")
    @PostMapping("page")
    public Result<IPage<AdminAftersaleListVo>> page(@RequestBody @Validated AftersalePageBo bo) {
        return Result.success(mallAdminService.aftersalePage(bo));
    }

    @Operation(summary = "售后审核")
    @PostMapping("audit")
    public Result<Void> audit(@RequestBody AftersaleAuditBo bo) {
        aftersaleService.audit(bo);
        return Result.success();
    }

    @Operation(summary = "确认退款（退货退款：用户已寄回）")
    @PostMapping("confirmRefund")
    public Result<Void> confirmRefund(@RequestBody AftersaleConfirmRefundBo bo) {
        aftersaleService.confirmRefund(bo);
        return Result.success();
    }
}
