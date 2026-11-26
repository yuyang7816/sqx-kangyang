package com.sqx.app.help.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.help.db.service.IHelpArticleService;
import com.sqx.app.help.db.service.IHelpCategoryService;
import com.sqx.app.help.domain.bo.*;
import com.sqx.app.help.domain.entity.HelpArticle;
import com.sqx.app.help.domain.entity.HelpCategory;
import com.sqx.app.help.domain.vo.HelpArticleVo;
import com.sqx.app.help.domain.vo.HelpCategoryVo;
import com.sqx.app.help.service.HelpService;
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
public class HelpServiceImpl implements HelpService {

    @Resource
    private IHelpArticleService iHelpArticleService;
    @Resource
    private IHelpCategoryService iHelpCategoryService;

    @Override
    public void saveArticle(HelpArticleSaveBo bo) {
        HelpCategory category = iHelpCategoryService.getById(bo.getCategoryId());
        if (category == null) {
            throw new BizException("帮助分类不存在");
        }
        HelpArticle entity = new HelpArticle();
        BeanUtils.copyProperties(bo, entity);
        entity.setCategoryName(category.getName());
        entity.setViews(0);
        if (StringUtils.isBlank(entity.getArticleCode())) {
            entity.setArticleCode("H" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        if (entity.getIsHot() == null) {
            entity.setIsHot(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iHelpArticleService.save(entity);
    }

    @Override
    public IPage<HelpArticleVo> pageArticle(HelpArticlePageBo bo) {
        Page<HelpArticle> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<HelpArticle> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getArticleCode()), HelpArticle::getArticleCode, bo.getArticleCode())
                .like(StringUtils.isNotBlank(bo.getTitle()), HelpArticle::getTitle, bo.getTitle())
                .eq(Objects.nonNull(bo.getCategoryId()), HelpArticle::getCategoryId, bo.getCategoryId())
                .like(StringUtils.isNotBlank(bo.getCategoryName()), HelpArticle::getCategoryName, bo.getCategoryName())
                .eq(Objects.nonNull(bo.getIsHot()), HelpArticle::getIsHot, bo.getIsHot())
                .eq(Objects.nonNull(bo.getStatus()), HelpArticle::getStatus, bo.getStatus())
                .orderByAsc(HelpArticle::getSort)
                .orderByDesc(HelpArticle::getUpdateTime);
        return iHelpArticleService.page(page, qw).convert(this::toArticleVo);
    }

    @Override
    public HelpArticleVo articleInfo(HelpArticleInfoBo bo) {
        HelpArticle entity = iHelpArticleService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toArticleVo(entity);
    }

    @Override
    public void updateArticle(HelpArticleUpdateBo bo) {
        HelpCategory category = iHelpCategoryService.getById(bo.getCategoryId());
        if (category == null) {
            throw new BizException("帮助分类不存在");
        }
        HelpArticle entity = new HelpArticle();
        BeanUtils.copyProperties(bo, entity);
        entity.setCategoryName(category.getName());
        iHelpArticleService.updateById(entity);
    }

    @Override
    public void deleteArticle(HelpArticleInfoBo bo) {
        iHelpArticleService.removeById(bo.getId());
    }

    @Override
    public void saveCategory(HelpCategorySaveBo bo) {
        HelpCategory entity = new HelpCategory();
        BeanUtils.copyProperties(bo, entity);
        if (StringUtils.isBlank(entity.getCategoryCode())) {
            entity.setCategoryCode("HC" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iHelpCategoryService.save(entity);
    }

    @Override
    public IPage<HelpCategoryVo> pageCategory(HelpCategoryPageBo bo) {
        Page<HelpCategory> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<HelpCategory> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getCategoryCode()), HelpCategory::getCategoryCode, bo.getCategoryCode())
                .like(StringUtils.isNotBlank(bo.getName()), HelpCategory::getName, bo.getName())
                .eq(Objects.nonNull(bo.getStatus()), HelpCategory::getStatus, bo.getStatus())
                .orderByAsc(HelpCategory::getSort);
        return iHelpCategoryService.page(page, qw).convert(this::toCategoryVo);
    }

    @Override
    public HelpCategoryVo categoryInfo(HelpCategoryInfoBo bo) {
        HelpCategory entity = iHelpCategoryService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toCategoryVo(entity);
    }

    @Override
    public void updateCategory(HelpCategoryUpdateBo bo) {
        HelpCategory entity = new HelpCategory();
        BeanUtils.copyProperties(bo, entity);
        iHelpCategoryService.updateById(entity);
    }

    @Override
    public void deleteCategory(HelpCategoryInfoBo bo) {
        iHelpCategoryService.removeById(bo.getId());
    }

    @Override
    public List<HelpCategoryVo> appCategories() {
        return iHelpCategoryService.list(new QueryWrapper<HelpCategory>().lambda()
                        .eq(HelpCategory::getStatus, 1)
                        .orderByAsc(HelpCategory::getSort))
                .stream().map(this::toCategoryVo).collect(Collectors.toList());
    }

    @Override
    public AppPageVo<HelpArticleVo> appList(Long categoryId, String keyword, Integer page, Integer limit) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<HelpArticle> p = new Page<>(pageNum, size);
        QueryWrapper<HelpArticle> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(HelpArticle::getStatus, 1)
                .eq(Objects.nonNull(categoryId), HelpArticle::getCategoryId, categoryId)
                .and(StringUtils.isNotBlank(keyword), w -> w.like(HelpArticle::getTitle, keyword)
                        .or().like(HelpArticle::getContent, keyword))
                .orderByAsc(HelpArticle::getSort)
                .orderByDesc(HelpArticle::getUpdateTime);
        IPage<HelpArticle> entityPage = iHelpArticleService.page(p, qw);
        List<HelpArticleVo> list = entityPage.getRecords().stream().map(this::toArticleVo).collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), (long) pageNum, size);
    }

    @Override
    public HelpArticleVo appDetail(Long id) {
        HelpArticle entity = iHelpArticleService.getById(id);
        if (entity == null || !Objects.equals(entity.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        HelpArticle update = new HelpArticle();
        update.setId(id);
        update.setViews((entity.getViews() == null ? 0 : entity.getViews()) + 1);
        iHelpArticleService.updateById(update);
        entity.setViews(update.getViews());
        return toArticleVo(entity);
    }

    @Override
    public List<HelpArticleVo> appHotFaqs() {
        return iHelpArticleService.list(new QueryWrapper<HelpArticle>().lambda()
                        .eq(HelpArticle::getStatus, 1)
                        .eq(HelpArticle::getIsHot, 1)
                        .orderByAsc(HelpArticle::getSort)
                        .orderByDesc(HelpArticle::getUpdateTime))
                .stream().map(this::toArticleVo).collect(Collectors.toList());
    }

    private HelpArticleVo toArticleVo(HelpArticle entity) {
        HelpArticleVo vo = new HelpArticleVo();
        BeanUtils.copyProperties(entity, vo);
        vo.setUpdatedAt(entity.getUpdateTime());
        return vo;
    }

    private HelpCategoryVo toCategoryVo(HelpCategory entity) {
        HelpCategoryVo vo = new HelpCategoryVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
