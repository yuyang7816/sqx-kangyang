package com.sqx.app.communitybase.regiondictionary.controller;

import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端 / 员工端：平台业务字典
 */
@Tag(name = "移动端-业务字典", description = "UniApp /app/dict/*")
@RestController
@RequestMapping("/app/dict")
public class AppDictController {

    @Resource
    private DictEnumService dictEnumService;

    @Operation(summary = "按类型拉取字典项（发布下拉 / 筛选）")
    @GetMapping("items")
    public Result<List<DictItemVo>> items(@RequestParam String type) {
        if (StringUtils.isBlank(type)) {
            return Result.success(Collections.emptyList());
        }
        return Result.success(dictEnumService.listByType(type.trim()));
    }

    @Operation(summary = "字典类型清单（管理说明用）")
    @GetMapping("types")
    public Result<List<Map<String, String>>> types() {
        return Result.success(Arrays.asList(
                typeRow(DictEnumService.TYPE_ACTIVITY, "社区活动发布/筛选"),
                typeRow(DictEnumService.TYPE_JOB, "岗位发布/筛选"),
                typeRow(DictEnumService.TYPE_DISH, "食堂菜品分类"),
                typeRow(DictEnumService.TYPE_MEAL, "食堂餐次"),
                typeRow(DictEnumService.TYPE_NEIGHBOR, "邻里发帖分类"),
                typeRow(DictEnumService.TYPE_HEALTH_METRIC, "健康指标类型"),
                typeRow(DictEnumService.TYPE_REPAIR, "报修类型"),
                typeRow(DictEnumService.TYPE_EXPRESS_COMPANY, "售后快递公司")
        ));
    }

    @Operation(summary = "编码转展示名")
    @GetMapping("label")
    public Result<Map<String, String>> label(@RequestParam String type, @RequestParam String code) {
        Map<String, String> data = new LinkedHashMap<>();
        data.put("type", type);
        data.put("code", code);
        data.put("label", dictEnumService.labelOf(type, code));
        return Result.success(data);
    }

    private static Map<String, String> typeRow(String type, String remark) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("type", type);
        m.put("remark", remark);
        return m;
    }
}
