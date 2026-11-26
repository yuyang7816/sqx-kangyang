package com.sqx.app.communitybase.regiondictionary.controller;

import com.sqx.app.communitybase.regiondictionary.domain.vo.RegionNodeVo;
import com.sqx.app.communitybase.regiondictionary.service.RegionDictionaryService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-省市区字典", description = "UniApp /app/region/*")
@RestController
@RequestMapping("/app/region")
public class AppRegionController {

    @Resource
    private RegionDictionaryService regionDictionaryService;

    @Operation(summary = "省市区三级树")
    @GetMapping("tree")
    public Result<List<RegionNodeVo>> tree() {
        return Result.success(regionDictionaryService.tree());
    }
}
