package com.sqx.app.help.controller;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.help.domain.vo.HelpArticleVo;
import com.sqx.app.help.domain.vo.HelpCategoryVo;
import com.sqx.app.help.service.HelpService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-帮助中心", description = "UniApp /app/help/*")
@RestController
@RequestMapping("/app/help")
public class AppHelpController {

    @Resource
    private HelpService helpService;

    @Operation(summary = "帮助分类")
    @GetMapping("categories")
    public Result<List<HelpCategoryVo>> categories() {
        return Result.success(helpService.appCategories());
    }

    @Operation(summary = "帮助文章列表")
    @GetMapping("list")
    public Result<AppPageVo<HelpArticleVo>> list(@RequestParam(required = false) Long categoryId,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(helpService.appList(categoryId, keyword, page, limit));
    }

    @Operation(summary = "帮助文章详情")
    @GetMapping("detail")
    public Result<HelpArticleVo> detail(@RequestParam Long id) {
        return Result.success(helpService.appDetail(id));
    }

    @Operation(summary = "热门FAQ")
    @GetMapping("faqs/hot")
    public Result<List<HelpArticleVo>> hotFaqs() {
        return Result.success(helpService.appHotFaqs());
    }
}
