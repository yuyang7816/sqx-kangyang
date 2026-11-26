package com.sqx.app.homeaggregation.controller;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.homeaggregation.domain.vo.HomeConfigVo;
import com.sqx.app.homeaggregation.domain.vo.SearchResultVo;
import com.sqx.app.homeaggregation.service.HomeAggregationService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-首页聚合", description = "UniApp /app/home/* /app/search/*")
@RestController
public class AppHomeController {

    @Resource
    private HomeAggregationService homeAggregationService;

    @Operation(summary = "首页聚合配置")
    @GetMapping("/app/home/config")
    public Result<HomeConfigVo> config(@RequestAttribute(required = false) Long userId) {
        return Result.success(homeAggregationService.getHomeConfig(userId));
    }

    @Operation(summary = "热搜词")
    @GetMapping("/app/search/hot")
    public Result<List<String>> hotSearch() {
        return Result.success(homeAggregationService.hotSearchKeywords());
    }

    @Operation(summary = "全局搜索")
    @GetMapping("/app/search")
    public Result<AppPageVo<SearchResultVo>> search(@RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false, defaultValue = "all") String scope,
                                                     @RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "10") Integer limit,
                                                     @RequestParam(required = false) Long communityId,
                                                     @RequestAttribute(required = false) Long userId) {
        return Result.success(homeAggregationService.search(keyword, scope, page, limit, userId, communityId));
    }
}
