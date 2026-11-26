package com.sqx.app.base.banner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.banner.domain.bo.*;
import com.sqx.app.base.banner.domain.vo.BannerVo;
import com.sqx.app.base.banner.service.BannerService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.entity.Banner;
import com.sqx.system.db.service.IBannerService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/5/16
 */
@Service
public class BannerServiceImpl implements BannerService {
    @Resource
    private IBannerService iBannerService;

    @Override
    public void saveInfo(BannerSaveBo bannerSaveBo) {
        if (bannerSaveBo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        Banner banner = new Banner();
        BeanUtils.copyProperties(bannerSaveBo, banner);
        banner.setState(1);

        iBannerService.save(banner);
    }

    @Override
    public IPage<BannerVo> pageInfo(BannerPageBo bannerPageBo) {
        Page<Banner> initPage = PageUtil.initPage(bannerPageBo.getPage(), bannerPageBo.getLimit());

        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(StringUtils.isNotBlank(bannerPageBo.getName()), Banner::getName, bannerPageBo.getName())
                .eq(Objects.nonNull(bannerPageBo.getClassify()), Banner::getClassify, bannerPageBo.getClassify())
                .eq(Objects.nonNull(bannerPageBo.getState()), Banner::getState, bannerPageBo.getState())
                .eq(Objects.nonNull(bannerPageBo.getCommunityId()), Banner::getCommunityId, bannerPageBo.getCommunityId())
                .orderByDesc(Banner::getCreateTime);

        IPage<Banner> iPage = iBannerService.page(initPage, queryWrapper);
        List<BannerVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (Banner record : iPage.getRecords()) {
                BannerVo vo = new BannerVo();
                BeanUtils.copyProperties(record, vo);
                vo.setState(normalizeState(record.getState()));
                voList.add(vo);
            }
        }

        IPage<BannerVo> voIPage = PageUtil.copyPage(iPage, voList);
        return voIPage;
    }

    @Override
    public BannerVo info(BannerInfoBo bannerInfoBo) {
        Banner banner = iBannerService.getById(bannerInfoBo.getId());
        if (Objects.isNull(banner)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }

        BannerVo vo = new BannerVo();
        BeanUtils.copyProperties(banner, vo);
        vo.setState(normalizeState(banner.getState()));
        return vo;
    }

    @Override
    public void updateInfo(BannerUpdateBo bannerUpdateBo) {
        Banner banner = new Banner();
        BeanUtils.copyProperties(bannerUpdateBo, banner);
        banner.setState(normalizeState(bannerUpdateBo.getState()));

        iBannerService.updateById(banner);
    }

    @Override
    public void delete(BannerInfoBo bannerInfoBo) {
        iBannerService.removeById(bannerInfoBo.getId());
    }

    @Override
    public void updateState(BannerUpdateStateBo bannerUpdateStateBo) {
        LambdaUpdateWrapper<Banner> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper
                .eq(Banner::getId, bannerUpdateStateBo.getId())
                .set(Banner::getState, normalizeState(bannerUpdateStateBo.getState()));

        iBannerService.update(new Banner(), updateWrapper);
    }

    /** 约定：1启用 2隐藏；历史脏数据 0 按隐藏处理 */
    private Integer normalizeState(Integer state) {
        if (state == null) {
            return 1;
        }
        if (state == 0) {
            return 2;
        }
        return state;
    }
}
