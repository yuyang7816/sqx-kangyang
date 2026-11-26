package com.sqx.app.communitybase.building.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.communitybase.building.db.service.IBuildingService;
import com.sqx.app.communitybase.building.domain.bo.BuildingInfoBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingPageBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingSaveBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingUpdateBo;
import com.sqx.app.communitybase.building.domain.entity.Building;
import com.sqx.app.communitybase.building.domain.vo.BuildingVo;
import com.sqx.app.communitybase.building.service.BuildingService;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BuildingServiceImpl implements BuildingService {

    @Resource
    private IBuildingService iBuildingService;
    @Resource
    private ICommunityService iCommunityService;

    @Override
    public void saveInfo(BuildingSaveBo bo) {
        validateCommunity(bo.getCommunityId());
        Building entity = new Building();
        BeanUtils.copyProperties(bo, entity);
        if (StringUtils.isBlank(entity.getBuildingCode())) {
            entity.setBuildingCode("BD" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        iBuildingService.save(entity);
    }

    @Override
    public IPage<BuildingVo> pageInfo(BuildingPageBo bo) {
        Page<Building> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        Set<Long> communityIds = resolveCommunityIds(bo.getCommunityName(), bo.getCommunityId());
        if (communityIds != null && communityIds.isEmpty()) {
            return new Page<>(bo.getPage(), bo.getLimit());
        }
        QueryWrapper<Building> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getBuildingName()), Building::getBuildingName, bo.getBuildingName())
                .eq(StringUtils.isNotBlank(bo.getBuildingCode()), Building::getBuildingCode, bo.getBuildingCode())
                .in(communityIds != null, Building::getCommunityId, communityIds)
                .eq(Objects.nonNull(bo.getStatus()), Building::getStatus, bo.getStatus())
                .orderByAsc(Building::getSort)
                .orderByDesc(Building::getCreateTime);
        IPage<Building> entityPage = iBuildingService.page(page, qw);
        return enrichPage(entityPage);
    }

    @Override
    public BuildingVo info(BuildingInfoBo bo) {
        Building entity = iBuildingService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.BUILDING_NOT_FOUND);
        }
        return enrichOne(entity);
    }

    @Override
    public void updateInfo(BuildingUpdateBo bo) {
        validateCommunity(bo.getCommunityId());
        Building entity = new Building();
        BeanUtils.copyProperties(bo, entity);
        iBuildingService.updateById(entity);
    }

    @Override
    public void delete(BuildingInfoBo bo) {
        iBuildingService.removeById(bo.getId());
    }

    @Override
    public List<BuildingVo> listByCommunity(Long communityId) {
        return iBuildingService.list(new QueryWrapper<Building>().lambda()
                        .eq(Building::getCommunityId, communityId)
                        .eq(Building::getStatus, 1)
                        .orderByAsc(Building::getSort))
                .stream().map(this::enrichOne).collect(Collectors.toList());
    }

    private Set<Long> resolveCommunityIds(String communityName, Long communityId) {
        if (Objects.nonNull(communityId)) {
            return Collections.singleton(communityId);
        }
        if (StringUtils.isBlank(communityName)) {
            return null;
        }
        return iCommunityService.list(new QueryWrapper<Community>().lambda()
                        .like(Community::getCommunityName, communityName))
                .stream().map(Community::getId).collect(Collectors.toSet());
    }

    private void validateCommunity(Long communityId) {
        if (iCommunityService.getById(communityId) == null) {
            throw new BizException(AppError.COMMUNITY_NOT_FOUND);
        }
    }

    private IPage<BuildingVo> enrichPage(IPage<Building> entityPage) {
        Set<Long> communityIds = entityPage.getRecords().stream()
                .map(Building::getCommunityId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Community> communityMap = communityIds.isEmpty() ? Collections.emptyMap()
                : iCommunityService.listByIds(communityIds).stream()
                .collect(Collectors.toMap(Community::getId, c -> c, (a, b) -> a));
        return entityPage.convert(b -> enrichOne(b, communityMap));
    }

    private BuildingVo enrichOne(Building entity) {
        Map<Long, Community> map = Collections.emptyMap();
        if (entity.getCommunityId() != null) {
            Community c = iCommunityService.getById(entity.getCommunityId());
            if (c != null) {
                map = Collections.singletonMap(c.getId(), c);
            }
        }
        return enrichOne(entity, map);
    }

    private BuildingVo enrichOne(Building entity, Map<Long, Community> communityMap) {
        BuildingVo vo = new BuildingVo();
        BeanUtils.copyProperties(entity, vo);
        Community c = communityMap.get(entity.getCommunityId());
        if (c != null) {
            vo.setCommunityName(c.getCommunityName());
            vo.setCommunityCode(c.getCommunityCode());
        }
        return vo;
    }
}
