package com.sqx.app.news.controller;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.domain.vo.NewsCategoryVo;
import com.sqx.app.news.service.NewsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "移动端-健康资讯", description = "UniApp /app/news/*")
@RestController
@RequestMapping("/app/news")
public class AppNewsController {

    @Resource
    private NewsService newsService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "资讯列表")
    @GetMapping("list")
    public Result<AppPageVo<NewsArticleVo>> list(@RequestParam(required = false) String category,
                                                  @RequestParam(defaultValue = "1") Integer page,
                                                  @RequestParam(defaultValue = "10") Integer limit,
                                                  @RequestParam(required = false) Long communityId,
                                                  @RequestAttribute(required = false) Long userId) {
        return Result.success(newsService.appList(category, page, limit, resolveCommunityId(communityId, userId)));
    }

    @Operation(summary = "资讯详情")
    @GetMapping("detail")
    public Result<NewsArticleVo> detail(@RequestParam Long id) {
        return Result.success(newsService.appDetail(id));
    }

    @Operation(summary = "资讯分类")
    @GetMapping("categories")
    public Result<List<NewsCategoryVo>> categories() {
        return Result.success(newsService.appCategories());
    }

    private Long resolveCommunityId(Long communityId, Long userId) {
        if (communityId != null) {
            return communityId;
        }
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }
}
