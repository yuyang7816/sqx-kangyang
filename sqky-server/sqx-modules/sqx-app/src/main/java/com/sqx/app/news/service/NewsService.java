package com.sqx.app.news.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.news.domain.bo.*;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.domain.vo.NewsCategoryVo;

import java.util.List;

public interface NewsService {

    void saveArticle(NewsArticleSaveBo bo);

    IPage<NewsArticleVo> pageArticle(NewsArticlePageBo bo);

    NewsArticleVo articleInfo(NewsArticleInfoBo bo);

    void updateArticle(NewsArticleUpdateBo bo);

    void deleteArticle(NewsArticleInfoBo bo);

    void saveCategory(NewsCategorySaveBo bo);

    IPage<NewsCategoryVo> pageCategory(NewsCategoryPageBo bo);

    NewsCategoryVo categoryInfo(NewsCategoryInfoBo bo);

    void updateCategory(NewsCategoryUpdateBo bo);

    void deleteCategory(NewsCategoryInfoBo bo);

    /** 兼容旧调用（limit 默认 10） */
    default AppPageVo<NewsArticleVo> appList(String category, Integer page, Long communityId) {
        return appList(category, page, null, communityId);
    }

    AppPageVo<NewsArticleVo> appList(String category, Integer page, Integer limit, Long communityId);

    /** 本社区已发布健康资讯总数（不含社区公告） */
    int countPublished(Long communityId);

    /** 本社区已发布社区公告总数 */
    int countNotices(Long communityId);

    NewsArticleVo appDetail(Long id);

    /** 居民端健康资讯分类（不含社区公告） */
    List<NewsCategoryVo> appCategories();

    /** 员工端发布分类（含社区公告，不含「推荐」虚拟分类） */
    List<NewsCategoryVo> staffCategories();
}
