package com.sqx.app.help.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.help.domain.bo.*;
import com.sqx.app.help.domain.vo.HelpArticleVo;
import com.sqx.app.help.domain.vo.HelpCategoryVo;
import com.sqx.app.help.service.HelpService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-帮助中心", description = "管理端-帮助分类与文章")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/help")
public class AdminHelpController {

    @Resource
    private HelpService helpService;

    @Operation(summary = "新增文章")
    @PostMapping("article/save")
    public Result<Void> saveArticle(@RequestBody @Validated HelpArticleSaveBo bo) {
        helpService.saveArticle(bo);
        return Result.success();
    }

    @Operation(summary = "文章分页")
    @PostMapping("article/page")
    public Result<IPage<HelpArticleVo>> pageArticle(@RequestBody @Validated HelpArticlePageBo bo) {
        return Result.success(helpService.pageArticle(bo));
    }

    @Operation(summary = "文章详情")
    @PostMapping("article/info")
    public Result<HelpArticleVo> articleInfo(@RequestBody @Validated HelpArticleInfoBo bo) {
        return Result.success(helpService.articleInfo(bo));
    }

    @Operation(summary = "更新文章")
    @PostMapping("article/update")
    public Result<Void> updateArticle(@RequestBody @Validated HelpArticleUpdateBo bo) {
        helpService.updateArticle(bo);
        return Result.success();
    }

    @Operation(summary = "删除文章")
    @PostMapping("article/delete")
    public Result<Void> deleteArticle(@RequestBody @Validated HelpArticleInfoBo bo) {
        helpService.deleteArticle(bo);
        return Result.success();
    }

    @Operation(summary = "新增分类")
    @PostMapping("category/save")
    public Result<Void> saveCategory(@RequestBody @Validated HelpCategorySaveBo bo) {
        helpService.saveCategory(bo);
        return Result.success();
    }

    @Operation(summary = "分类分页")
    @PostMapping("category/page")
    public Result<IPage<HelpCategoryVo>> pageCategory(@RequestBody @Validated HelpCategoryPageBo bo) {
        return Result.success(helpService.pageCategory(bo));
    }

    @Operation(summary = "分类详情")
    @PostMapping("category/info")
    public Result<HelpCategoryVo> categoryInfo(@RequestBody @Validated HelpCategoryInfoBo bo) {
        return Result.success(helpService.categoryInfo(bo));
    }

    @Operation(summary = "更新分类")
    @PostMapping("category/update")
    public Result<Void> updateCategory(@RequestBody @Validated HelpCategoryUpdateBo bo) {
        helpService.updateCategory(bo);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @PostMapping("category/delete")
    public Result<Void> deleteCategory(@RequestBody @Validated HelpCategoryInfoBo bo) {
        helpService.deleteCategory(bo);
        return Result.success();
    }
}
