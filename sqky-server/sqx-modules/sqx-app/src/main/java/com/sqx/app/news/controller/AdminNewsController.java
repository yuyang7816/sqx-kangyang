package com.sqx.app.news.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.news.domain.bo.*;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.domain.vo.NewsCategoryVo;
import com.sqx.app.news.service.NewsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-健康资讯", description = "管理端-资讯分类与文章")
@RestController
@RequestMapping(BaseConstant.BASE_ADMIN_PREFIX + "/news")
public class AdminNewsController {

    @Resource
    private NewsService newsService;

    @Operation(summary = "新增文章")
    @PostMapping("article/save")
    public Result<Void> saveArticle(@RequestBody @Validated NewsArticleSaveBo bo) {
        newsService.saveArticle(bo);
        return Result.success();
    }

    @Operation(summary = "文章分页")
    @PostMapping("article/page")
    public Result<IPage<NewsArticleVo>> pageArticle(@RequestBody @Validated NewsArticlePageBo bo) {
        return Result.success(newsService.pageArticle(bo));
    }

    @Operation(summary = "文章详情")
    @PostMapping("article/info")
    public Result<NewsArticleVo> articleInfo(@RequestBody @Validated NewsArticleInfoBo bo) {
        return Result.success(newsService.articleInfo(bo));
    }

    @Operation(summary = "更新文章")
    @PostMapping("article/update")
    public Result<Void> updateArticle(@RequestBody @Validated NewsArticleUpdateBo bo) {
        newsService.updateArticle(bo);
        return Result.success();
    }

    @Operation(summary = "删除文章")
    @PostMapping("article/delete")
    public Result<Void> deleteArticle(@RequestBody @Validated NewsArticleInfoBo bo) {
        newsService.deleteArticle(bo);
        return Result.success();
    }

    @Operation(summary = "新增分类")
    @PostMapping("category/save")
    public Result<Void> saveCategory(@RequestBody @Validated NewsCategorySaveBo bo) {
        newsService.saveCategory(bo);
        return Result.success();
    }

    @Operation(summary = "分类分页")
    @PostMapping("category/page")
    public Result<IPage<NewsCategoryVo>> pageCategory(@RequestBody @Validated NewsCategoryPageBo bo) {
        return Result.success(newsService.pageCategory(bo));
    }

    @Operation(summary = "分类详情")
    @PostMapping("category/info")
    public Result<NewsCategoryVo> categoryInfo(@RequestBody @Validated NewsCategoryInfoBo bo) {
        return Result.success(newsService.categoryInfo(bo));
    }

    @Operation(summary = "更新分类")
    @PostMapping("category/update")
    public Result<Void> updateCategory(@RequestBody @Validated NewsCategoryUpdateBo bo) {
        newsService.updateCategory(bo);
        return Result.success();
    }

    @Operation(summary = "删除分类")
    @PostMapping("category/delete")
    public Result<Void> deleteCategory(@RequestBody @Validated NewsCategoryInfoBo bo) {
        newsService.deleteCategory(bo);
        return Result.success();
    }
}
