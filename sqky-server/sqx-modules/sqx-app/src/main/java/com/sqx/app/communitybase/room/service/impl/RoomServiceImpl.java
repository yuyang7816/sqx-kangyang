package com.sqx.app.communitybase.room.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.communitybase.building.db.service.IBuildingService;
import com.sqx.app.communitybase.building.domain.entity.Building;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.communitybase.room.db.service.IRoomService;
import com.sqx.app.communitybase.room.domain.bo.RoomInfoBo;
import com.sqx.app.communitybase.room.domain.bo.RoomPageBo;
import com.sqx.app.communitybase.room.domain.bo.RoomSaveBo;
import com.sqx.app.communitybase.room.domain.bo.RoomUpdateBo;
import com.sqx.app.communitybase.room.domain.entity.Room;
import com.sqx.app.communitybase.room.domain.vo.RoomVo;
import com.sqx.app.communitybase.room.service.RoomService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {

    @Resource
    private IRoomService iRoomService;
    @Resource
    private IBuildingService iBuildingService;
    @Resource
    private ICommunityService iCommunityService;

    @Override
    public void saveInfo(RoomSaveBo bo) {
        Building building = iBuildingService.getById(bo.getBuildingId());
        if (building == null) {
            throw new BizException(AppError.BUILDING_NOT_FOUND);
        }
        Room entity = new Room();
        BeanUtils.copyProperties(bo, entity);
        entity.setCommunityId(building.getCommunityId());
        iRoomService.save(entity);
    }

    @Override
    public IPage<RoomVo> pageInfo(RoomPageBo bo) {
        Page<Room> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        Set<Long> buildingIds = resolveBuildingIds(bo);
        if (buildingIds != null && buildingIds.isEmpty()) {
            return new Page<>(bo.getPage(), bo.getLimit());
        }
        QueryWrapper<Room> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getRoomNo()), Room::getRoomNo, bo.getRoomNo())
                .in(buildingIds != null, Room::getBuildingId, buildingIds)
                .eq(Objects.nonNull(bo.getCommunityId()), Room::getCommunityId, bo.getCommunityId())
                .eq(Objects.nonNull(bo.getStatus()), Room::getStatus, bo.getStatus())
                .orderByDesc(Room::getCreateTime);
        return enrichPage(iRoomService.page(page, qw));
    }

    @Override
    public RoomVo info(RoomInfoBo bo) {
        Room entity = iRoomService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.ROOM_NOT_FOUND);
        }
        return enrichOne(entity);
    }

    @Override
    public void updateInfo(RoomUpdateBo bo) {
        Building building = iBuildingService.getById(bo.getBuildingId());
        if (building == null) {
            throw new BizException(AppError.BUILDING_NOT_FOUND);
        }
        Room entity = new Room();
        BeanUtils.copyProperties(bo, entity);
        entity.setCommunityId(building.getCommunityId());
        iRoomService.updateById(entity);
    }

    @Override
    public void delete(RoomInfoBo bo) {
        iRoomService.removeById(bo.getId());
    }

    @Override
    public List<RoomVo> listByBuilding(Long buildingId) {
        return iRoomService.list(new QueryWrapper<Room>().lambda()
                        .eq(Room::getBuildingId, buildingId)
                        .eq(Room::getStatus, 1)
                        .orderByAsc(Room::getRoomNo))
                .stream().map(this::enrichOne).collect(Collectors.toList());
    }

    private Set<Long> resolveBuildingIds(RoomPageBo bo) {
        if (Objects.nonNull(bo.getBuildingId())) {
            return Collections.singleton(bo.getBuildingId());
        }
        QueryWrapper<Building> qw = new QueryWrapper<>();
        qw.lambda().like(StringUtils.isNotBlank(bo.getBuildingName()), Building::getBuildingName, bo.getBuildingName());
        if (StringUtils.isNotBlank(bo.getCommunityName())) {
            Set<Long> communityIds = iCommunityService.list(new QueryWrapper<Community>().lambda()
                            .like(Community::getCommunityName, bo.getCommunityName()))
                    .stream().map(Community::getId).collect(Collectors.toSet());
            if (communityIds.isEmpty()) {
                return Collections.emptySet();
            }
            qw.lambda().in(Building::getCommunityId, communityIds);
        }
        if (StringUtils.isBlank(bo.getBuildingName()) && StringUtils.isBlank(bo.getCommunityName())) {
            return null;
        }
        return iBuildingService.list(qw).stream().map(Building::getId).collect(Collectors.toSet());
    }

    private IPage<RoomVo> enrichPage(IPage<Room> entityPage) {
        Set<Long> buildingIds = entityPage.getRecords().stream().map(Room::getBuildingId).collect(Collectors.toSet());
        Map<Long, Building> buildingMap = buildingIds.isEmpty() ? Collections.emptyMap()
                : iBuildingService.listByIds(buildingIds).stream()
                .collect(Collectors.toMap(Building::getId, b -> b, (a, b) -> a));
        Set<Long> communityIds = buildingMap.values().stream().map(Building::getCommunityId).collect(Collectors.toSet());
        Map<Long, Community> communityMap = communityIds.isEmpty() ? Collections.emptyMap()
                : iCommunityService.listByIds(communityIds).stream()
                .collect(Collectors.toMap(Community::getId, c -> c, (a, b) -> a));
        return entityPage.convert(r -> enrichOne(r, buildingMap, communityMap));
    }

    private RoomVo enrichOne(Room entity) {
        Map<Long, Building> buildingMap = Collections.emptyMap();
        Map<Long, Community> communityMap = Collections.emptyMap();
        if (entity.getBuildingId() != null) {
            Building b = iBuildingService.getById(entity.getBuildingId());
            if (b != null) {
                buildingMap = Collections.singletonMap(b.getId(), b);
                Community c = iCommunityService.getById(b.getCommunityId());
                if (c != null) {
                    communityMap = Collections.singletonMap(c.getId(), c);
                }
            }
        }
        return enrichOne(entity, buildingMap, communityMap);
    }

    private RoomVo enrichOne(Room entity, Map<Long, Building> buildingMap, Map<Long, Community> communityMap) {
        RoomVo vo = new RoomVo();
        BeanUtils.copyProperties(entity, vo);
        Building b = buildingMap.get(entity.getBuildingId());
        if (b != null) {
            vo.setBuildingName(b.getBuildingName());
            Community c = communityMap.get(b.getCommunityId());
            if (c != null) {
                vo.setCommunityName(c.getCommunityName());
            }
        }
        return vo;
    }
}
