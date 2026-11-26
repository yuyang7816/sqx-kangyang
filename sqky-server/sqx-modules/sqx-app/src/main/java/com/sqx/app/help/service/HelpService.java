package com.sqx.app.help.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.help.domain.bo.*;
import com.sqx.app.help.domain.vo.HelpArticleVo;
import com.sqx.app.help.domain.vo.HelpCategoryVo;

import java.util.List;

public interface HelpService {

    void saveArticle(HelpArticleSaveBo bo);

    IPage<HelpArticleVo> pageArticle(HelpArticlePageBo bo);

    HelpArticleVo articleInfo(HelpArticleInfoBo bo);

    void updateArticle(HelpArticleUpdateBo bo);

    void deleteArticle(HelpArticleInfoBo bo);

    void saveCategory(HelpCategorySaveBo bo);

    IPage<HelpCategoryVo> pageCategory(HelpCategoryPageBo bo);

    HelpCategoryVo categoryInfo(HelpCategoryInfoBo bo);

    void updateCategory(HelpCategoryUpdateBo bo);

    void deleteCategory(HelpCategoryInfoBo bo);

    List<HelpCategoryVo> appCategories();

    AppPageVo<HelpArticleVo> appList(Long categoryId, String keyword, Integer page, Integer limit);

    HelpArticleVo appDetail(Long id);

    List<HelpArticleVo> appHotFaqs();
}
