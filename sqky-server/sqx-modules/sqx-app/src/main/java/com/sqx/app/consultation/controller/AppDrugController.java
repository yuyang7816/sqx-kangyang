package com.sqx.app.consultation.controller;

import com.sqx.app.consultation.domain.vo.DrugDetailVo;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "移动端-药品", description = "UniApp /app/drug/*")
@RestController
@RequestMapping("/app/drug")
public class AppDrugController {

    @Resource
    private ConsultationService consultationService;

    @Operation(summary = "药品详情")
    @GetMapping("detail")
    public Result<DrugDetailVo> detail(@RequestParam Long drugId) {
        return Result.success(consultationService.drugDetail(drugId));
    }
}
