package com.sqx.app.news.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.news.db.service.INewsArticleService;
import com.sqx.app.news.db.service.INewsCategoryService;
import com.sqx.app.news.domain.bo.*;
import com.sqx.app.news.domain.entity.NewsArticle;
import com.sqx.app.news.domain.entity.NewsCategory;
import com.sqx.app.news.domain.vo.NewsArticleVo;
import com.sqx.app.news.domain.vo.NewsCategoryVo;
import com.sqx.app.news.service.NewsService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class NewsServiceImpl implements NewsService {

    public static final String NOTICE_CATEGORY_CODE = "notice";
    public static final String NOTICE_CATEGORY_NAME = "社区公告";

    @Resource
    private INewsArticleService iNewsArticleService;
    @Resource
    private INewsCategoryService iNewsCategoryService;

    @Override
    public void saveArticle(NewsArticleSaveBo bo) {
        if (bo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        NewsCategory category = iNewsCategoryService.getById(bo.getCategoryId());
        if (category == null) {
            throw new BizException("资讯分类不存在");
        }
        if ("recommend".equals(category.getCategoryCode()) || "推荐".equals(category.getCategoryName())) {
            throw new BizException("请选择具体分类，「推荐」请使用是否推荐字段");
        }
        NewsArticle entity = new NewsArticle();
        BeanUtils.copyProperties(bo, entity);
        if (StringUtils.isBlank(entity.getArticleCode())) {
            entity.setArticleCode("N" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        entity.setCategoryName(category.getCategoryName());
        entity.setViews(0);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (isNoticeCategory(category)) {
            entity.setIsRecommend(0);
        } else if (entity.getIsRecommend() == null) {
            entity.setIsRecommend(0);
        }
        if (entity.getPublishDate() == null && Objects.equals(entity.getStatus(), 1)) {
            entity.setPublishDate(java.time.LocalDate.now());
        }
        iNewsArticleService.save(entity);
    }

    @Override
    public IPage<NewsArticleVo> pageArticle(NewsArticlePageBo bo) {
        Page<NewsArticle> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<NewsArticle> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getArticleCode()), NewsArticle::getArticleCode, bo.getArticleCode())
                .like(StringUtils.isNotBlank(bo.getTitle()), NewsArticle::getTitle, bo.getTitle())
                .eq(Objects.nonNull(bo.getCategoryId()), NewsArticle::getCategoryId, bo.getCategoryId())
                .like(StringUtils.isNotBlank(bo.getCategoryName()), NewsArticle::getCategoryName, bo.getCategoryName())
                .eq(Objects.nonNull(bo.getStatus()), NewsArticle::getStatus, bo.getStatus())
                .eq(Objects.nonNull(bo.getIsRecommend()), NewsArticle::getIsRecommend, bo.getIsRecommend())
                .eq(Objects.nonNull(bo.getCommunityId()), NewsArticle::getCommunityId, bo.getCommunityId())
                .eq(Objects.nonNull(bo.getPublisherUserId()), NewsArticle::getPublisherUserId, bo.getPublisherUserId())
                .orderByAsc(NewsArticle::getSort)
                .orderByDesc(NewsArticle::getPublishDate);
        return iNewsArticleService.page(page, qw).convert(this::toArticleVo);
    }

    @Override
    public NewsArticleVo articleInfo(NewsArticleInfoBo bo) {
        NewsArticle entity = iNewsArticleService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toArticleVo(entity);
    }

    @Override
    public void updateArticle(NewsArticleUpdateBo bo) {
        NewsArticle existing = iNewsArticleService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        NewsCategory category = iNewsCategoryService.getById(bo.getCategoryId());
        if (category == null) {
            throw new BizException("资讯分类不存在");
        }
        if ("recommend".equals(category.getCategoryCode()) || "推荐".equals(category.getCategoryName())) {
            throw new BizException("请选择具体分类，「推荐」请使用是否推荐字段");
        }
        NewsArticle entity = new NewsArticle();
        BeanUtils.copyProperties(bo, entity);
        if (StringUtils.isBlank(entity.getArticleCode())) {
            entity.setArticleCode(existing.getArticleCode());
        }
        if (entity.getCommunityId() == null) {
            entity.setCommunityId(existing.getCommunityId());
        }
        if (isNoticeCategory(category)) {
            entity.setIsRecommend(0);
        } else if (entity.getIsRecommend() == null) {
            entity.setIsRecommend(existing.getIsRecommend() == null ? 0 : existing.getIsRecommend());
        }
        entity.setCategoryName(category.getCategoryName());
        iNewsArticleService.updateById(entity);
    }

    @Override
    public void deleteArticle(NewsArticleInfoBo bo) {
        iNewsArticleService.removeById(bo.getId());
    }

    @Override
    public void saveCategory(NewsCategorySaveBo bo) {
        NewsCategory entity = new NewsCategory();
        BeanUtils.copyProperties(bo, entity);
        if (StringUtils.isBlank(entity.getCategoryCode())) {
            entity.setCategoryCode("NC" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iNewsCategoryService.save(entity);
    }

    @Override
    public IPage<NewsCategoryVo> pageCategory(NewsCategoryPageBo bo) {
        Page<NewsCategory> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<NewsCategory> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getCategoryCode()), NewsCategory::getCategoryCode, bo.getCategoryCode())
                .like(StringUtils.isNotBlank(bo.getCategoryName()), NewsCategory::getCategoryName, bo.getCategoryName())
                .eq(Objects.nonNull(bo.getStatus()), NewsCategory::getStatus, bo.getStatus())
                .orderByAsc(NewsCategory::getSort);
        return iNewsCategoryService.page(page, qw).convert(this::toCategoryVo);
    }

    @Override
    public NewsCategoryVo categoryInfo(NewsCategoryInfoBo bo) {
        NewsCategory entity = iNewsCategoryService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toCategoryVo(entity);
    }

    @Override
    public void updateCategory(NewsCategoryUpdateBo bo) {
        NewsCategory entity = new NewsCategory();
        BeanUtils.copyProperties(bo, entity);
        iNewsCategoryService.updateById(entity);
    }

    @Override
    public void deleteCategory(NewsCategoryInfoBo bo) {
        iNewsCategoryService.removeById(bo.getId());
    }

    @Override
    public AppPageVo<NewsArticleVo> appList(String category, Integer page, Integer limit, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        if (communityId == null) {
            return AppPageVo.of(java.util.Collections.emptyList(), 0L, (long) pageNum, size);
        }
        Page<NewsArticle> p = new Page<>(pageNum, size);
        QueryWrapper<NewsArticle> qw = new QueryWrapper<>();
        qw.lambda().eq(NewsArticle::getStatus, 1).eq(NewsArticle::getCommunityId, communityId);
        if (isNoticeCategoryParam(category)) {
            applyNoticeOnly(qw);
        } else {
            excludeNotice(qw);
            if ("recommend".equals(category) || "推荐".equals(category)) {
                qw.lambda().eq(NewsArticle::getIsRecommend, 1);
            } else if (StringUtils.isNotBlank(category)) {
                NewsCategory cat = iNewsCategoryService.getOne(new QueryWrapper<NewsCategory>().lambda()
                        .eq(NewsCategory::getCategoryCode, category)
                        .or()
                        .eq(NewsCategory::getCategoryName, category)
                        .last("LIMIT 1"));
                if (cat != null) {
                    qw.lambda().eq(NewsArticle::getCategoryId, cat.getId());
                } else {
                    qw.lambda().eq(NewsArticle::getCategoryName, category);
                }
            }
        }
        qw.lambda().orderByAsc(NewsArticle::getSort).orderByDesc(NewsArticle::getPublishDate);
        IPage<NewsArticle> entityPage = iNewsArticleService.page(p, qw);
        List<NewsArticleVo> list = entityPage.getRecords().stream().map(this::toArticleVo).collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), (long) pageNum, size);
    }

    @Override
    public int countPublished(Long communityId) {
        if (communityId == null) {
            return 0;
        }
        QueryWrapper<NewsArticle> qw = new QueryWrapper<>();
        qw.lambda().eq(NewsArticle::getStatus, 1).eq(NewsArticle::getCommunityId, communityId);
        excludeNotice(qw);
        return (int) iNewsArticleService.count(qw);
    }

    @Override
    public int countNotices(Long communityId) {
        if (communityId == null) {
            return 0;
        }
        QueryWrapper<NewsArticle> qw = new QueryWrapper<>();
        qw.lambda().eq(NewsArticle::getStatus, 1).eq(NewsArticle::getCommunityId, communityId);
        applyNoticeOnly(qw);
        return (int) iNewsArticleService.count(qw);
    }

    @Override
    public NewsArticleVo appDetail(Long id) {
        NewsArticle entity = iNewsArticleService.getById(id);
        if (entity == null || !Objects.equals(entity.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        NewsArticle update = new NewsArticle();
        update.setId(id);
        update.setViews((entity.getViews() == null ? 0 : entity.getViews()) + 1);
        iNewsArticleService.updateById(update);
        entity.setViews(update.getViews());
        return toArticleVo(entity);
    }

    @Override
    public List<NewsCategoryVo> appCategories() {
        return listEnabledCategories(false, true);
    }

    @Override
    public List<NewsCategoryVo> staffCategories() {
        return listEnabledCategories(true, false);
    }

    private List<NewsCategoryVo> listEnabledCategories(boolean includeNotice, boolean includeRecommend) {
        return iNewsCategoryService.list(new QueryWrapper<NewsCategory>().lambda()
                        .eq(NewsCategory::getStatus, 1)
                        .orderByAsc(NewsCategory::getSort))
                .stream()
                .filter(c -> includeNotice || !isNoticeCategory(c))
                .filter(c -> includeRecommend || !isRecommendCategory(c))
                .map(this::toCategoryVo)
                .collect(Collectors.toList());
    }

    private boolean isRecommendCategory(NewsCategory category) {
        return category != null && ("recommend".equals(category.getCategoryCode())
                || "推荐".equals(category.getCategoryName()));
    }

    private boolean isNoticeCategory(NewsCategory category) {
        return category != null && isNoticeCategoryParam(category.getCategoryCode(), category.getCategoryName());
    }

    private boolean isNoticeCategoryParam(String category) {
        return isNoticeCategoryParam(category, category);
    }

    private boolean isNoticeCategoryParam(String code, String name) {
        return NOTICE_CATEGORY_CODE.equals(code)
                || NOTICE_CATEGORY_NAME.equals(code)
                || NOTICE_CATEGORY_NAME.equals(name)
                || "公告".equals(code)
                || "公告".equals(name);
    }

    private NewsCategory findNoticeCategory() {
        return iNewsCategoryService.getOne(new QueryWrapper<NewsCategory>().lambda()
                .eq(NewsCategory::getCategoryCode, NOTICE_CATEGORY_CODE)
                .or()
                .eq(NewsCategory::getCategoryName, NOTICE_CATEGORY_NAME)
                .last("LIMIT 1"));
    }

    private void excludeNotice(QueryWrapper<NewsArticle> qw) {
        NewsCategory notice = findNoticeCategory();
        if (notice != null) {
            qw.lambda().ne(NewsArticle::getCategoryId, notice.getId());
        }
        qw.lambda()
                .ne(NewsArticle::getCategoryName, NOTICE_CATEGORY_NAME)
                .ne(NewsArticle::getCategoryName, "公告");
    }

    private void applyNoticeOnly(QueryWrapper<NewsArticle> qw) {
        NewsCategory notice = findNoticeCategory();
        if (notice != null) {
            qw.lambda().and(w -> w.eq(NewsArticle::getCategoryId, notice.getId())
                    .or().eq(NewsArticle::getCategoryName, NOTICE_CATEGORY_NAME)
                    .or().eq(NewsArticle::getCategoryName, "公告"));
            return;
        }
        qw.lambda().and(w -> w.eq(NewsArticle::getCategoryName, NOTICE_CATEGORY_NAME)
                .or().eq(NewsArticle::getCategoryName, "公告")
                .or().eq(NewsArticle::getCategoryName, NOTICE_CATEGORY_CODE));
    }

    private NewsArticleVo toArticleVo(NewsArticle entity) {
        NewsArticleVo vo = new NewsArticleVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private NewsCategoryVo toCategoryVo(NewsCategory entity) {
        NewsCategoryVo vo = new NewsCategoryVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setName(entity.getCategoryName());
        vo.setCategoryName(entity.getCategoryName());
        return vo;
    }
}
