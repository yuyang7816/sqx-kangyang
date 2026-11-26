package com.sqx.app.communitybase.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.bo.CommunityInfoBo;
import com.sqx.app.communitybase.community.domain.bo.CommunityPageBo;
import com.sqx.app.communitybase.community.domain.bo.CommunitySaveBo;
import com.sqx.app.communitybase.community.domain.bo.CommunityUpdateBo;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.communitybase.community.domain.vo.CommunityVo;
import com.sqx.app.communitybase.community.service.CommunityService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GeoDistanceUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CommunityServiceImpl implements CommunityService {

    @Resource
    private ICommunityService iCommunityService;

    @Override
    public void saveInfo(CommunitySaveBo bo) {
        Community entity = new Community();
        BeanUtils.copyProperties(bo, entity);
        if (StringUtils.isBlank(entity.getCommunityCode())) {
            entity.setCommunityCode("CM" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        iCommunityService.save(entity);
    }

    @Override
    public IPage<CommunityVo> pageInfo(CommunityPageBo bo) {
        Page<Community> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Community> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getCommunityName()), Community::getCommunityName, bo.getCommunityName())
                .eq(StringUtils.isNotBlank(bo.getCommunityCode()), Community::getCommunityCode, bo.getCommunityCode())
                .eq(Objects.nonNull(bo.getStatus()), Community::getStatus, bo.getStatus())
                .orderByAsc(Community::getSort)
                .orderByDesc(Community::getCreateTime);
        IPage<Community> entityPage = iCommunityService.page(page, qw);
        return entityPage.convert(this::toVo);
    }

    @Override
    public CommunityVo info(CommunityInfoBo bo) {
        Community entity = iCommunityService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.COMMUNITY_NOT_FOUND);
        }
        return toVo(entity);
    }

    @Override
    public void updateInfo(CommunityUpdateBo bo) {
        Community entity = new Community();
        BeanUtils.copyProperties(bo, entity);
        iCommunityService.updateById(entity);
    }

    @Override
    public void delete(CommunityInfoBo bo) {
        iCommunityService.removeById(bo.getId());
    }

    @Override
    public List<CommunityVo> listEnabled() {
        return listEnabled(null, null);
    }

    @Override
    public List<CommunityVo> listEnabled(Double userLatitude, Double userLongitude) {
        List<CommunityVo> list = iCommunityService.list(new QueryWrapper<Community>().lambda()
                        .eq(Community::getStatus, 1)
                        .orderByAsc(Community::getSort))
                .stream().map(this::toVo).collect(Collectors.toList());
        if (GeoDistanceUtil.isValidCoordinate(userLatitude, userLongitude)) {
            for (CommunityVo vo : list) {
                applyDistance(vo, userLatitude, userLongitude);
            }
            list.sort(Comparator.comparing(
                    vo -> vo.getDistanceMeters() == null ? Long.MAX_VALUE : vo.getDistanceMeters()));
        }
        return list;
    }

    @Override
    public CommunityVo infoWithDistance(CommunityInfoBo bo, Double userLatitude, Double userLongitude) {
        CommunityVo vo = info(bo);
        if (GeoDistanceUtil.isValidCoordinate(userLatitude, userLongitude)) {
            applyDistance(vo, userLatitude, userLongitude);
        }
        return vo;
    }

    private void applyDistance(CommunityVo vo, double userLat, double userLng) {
        BigDecimal lat = vo.getLatitude();
        BigDecimal lng = vo.getLongitude();
        if (lat == null || lng == null) {
            return;
        }
        long meters = GeoDistanceUtil.distanceMeters(userLat, userLng, lat.doubleValue(), lng.doubleValue());
        vo.setDistanceMeters(meters);
        vo.setDistanceText(GeoDistanceUtil.formatDistance(meters));
    }

    private CommunityVo toVo(Community entity) {
        CommunityVo vo = new CommunityVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
