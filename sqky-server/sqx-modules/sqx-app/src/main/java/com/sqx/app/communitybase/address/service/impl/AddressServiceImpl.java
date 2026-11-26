package com.sqx.app.communitybase.address.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.communitybase.address.db.service.IUserAddressService;
import com.sqx.app.communitybase.address.domain.bo.AddressEditBo;
import com.sqx.app.communitybase.address.domain.bo.AddressSaveBo;
import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import com.sqx.app.communitybase.address.domain.vo.AddressVo;
import com.sqx.app.communitybase.address.service.AddressService;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AddressServiceImpl implements AddressService {

    private static final int MAX_ADDRESS_COUNT = 20;

    @Resource
    private IUserAddressService iUserAddressService;
    @Resource
    private ICommunityService iCommunityService;

    @Override
    public List<AddressVo> listByUser(Long userId) {
        List<UserAddress> list = iUserAddressService.list(new QueryWrapper<UserAddress>().lambda()
                .eq(UserAddress::getUserId, userId)
                .orderByAsc(UserAddress::getId));
        return enrichList(list);
    }

    @Override
    public AppPageVo<AddressVo> listByUserPage(Long userId, Integer page, Integer limit) {
        long pageNum = page == null || page < 1 ? 1L : page.longValue();
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<UserAddress> p = PageUtil.initPage(pageNum, size);
        Page<UserAddress> result = iUserAddressService.page(p, new QueryWrapper<UserAddress>().lambda()
                .eq(UserAddress::getUserId, userId)
                .orderByAsc(UserAddress::getId));
        List<AddressVo> list = enrichList(result.getRecords());
        return AppPageVo.of(list, result.getTotal(), pageNum, size);
    }

    @Override
    public AddressVo getDefault(Long userId) {
        UserAddress address = iUserAddressService.getOne(new QueryWrapper<UserAddress>().lambda()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1)
                .last("LIMIT 1"));
        if (address == null) {
            address = iUserAddressService.getOne(new QueryWrapper<UserAddress>().lambda()
                    .eq(UserAddress::getUserId, userId)
                    .orderByDesc(UserAddress::getUpdateTime)
                    .last("LIMIT 1"));
        }
        if (address == null) {
            return null;
        }
        return enrichOne(address);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(Long userId, AddressSaveBo bo) {
        long count = iUserAddressService.count(new QueryWrapper<UserAddress>().lambda()
                .eq(UserAddress::getUserId, userId));
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BizException(AppError.ADDRESS_LIMIT_EXCEEDED);
        }
        UserAddress entity = new UserAddress();
        BeanUtils.copyProperties(bo, entity);
        entity.setUserId(userId);
        if (entity.getIsDefault() == null) {
            entity.setIsDefault(count == 0 ? 1 : 0);
        }
        if (Objects.equals(entity.getIsDefault(), 1)) {
            clearDefault(userId);
        }
        iUserAddressService.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void edit(Long userId, AddressEditBo bo) {
        UserAddress existing = getOwnedAddress(userId, bo.getId());
        UserAddress entity = new UserAddress();
        BeanUtils.copyProperties(bo, entity);
        entity.setUserId(userId);
        if (Objects.equals(entity.getIsDefault(), 1)) {
            clearDefault(userId);
        }
        iUserAddressService.updateById(entity);
        if (existing.getIsDefault() == 1 && !Objects.equals(entity.getIsDefault(), 1)) {
            ensureOneDefault(userId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void setDefault(Long userId, Long id) {
        getOwnedAddress(userId, id);
        clearDefault(userId);
        iUserAddressService.update(new UserAddress(), new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getId, id)
                .set(UserAddress::getIsDefault, 1));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long userId, Long id) {
        UserAddress existing = getOwnedAddress(userId, id);
        iUserAddressService.removeById(id);
        if (Objects.equals(existing.getIsDefault(), 1)) {
            ensureOneDefault(userId);
        }
    }

    private UserAddress getOwnedAddress(Long userId, Long id) {
        UserAddress address = iUserAddressService.getById(id);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BizException(AppError.ADDRESS_NOT_FOUND);
        }
        return address;
    }

    private void clearDefault(Long userId) {
        iUserAddressService.update(new UserAddress(), new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, 0));
    }

    private void ensureOneDefault(Long userId) {
        UserAddress first = iUserAddressService.getOne(new QueryWrapper<UserAddress>().lambda()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getUpdateTime)
                .last("LIMIT 1"));
        if (first != null) {
            iUserAddressService.update(new UserAddress(), new LambdaUpdateWrapper<UserAddress>()
                    .eq(UserAddress::getId, first.getId())
                    .set(UserAddress::getIsDefault, 1));
        }
    }

    private List<AddressVo> enrichList(List<UserAddress> list) {
        Set<Long> communityIds = list.stream().map(UserAddress::getCommunityId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Community> communityMap = communityIds.isEmpty() ? java.util.Collections.emptyMap()
                : iCommunityService.listByIds(communityIds).stream()
                .collect(Collectors.toMap(Community::getId, c -> c, (a, b) -> a));
        return list.stream().map(a -> enrichOne(a, communityMap)).collect(Collectors.toList());
    }

    private AddressVo enrichOne(UserAddress entity) {
        Map<Long, Community> communityMap = java.util.Collections.emptyMap();
        if (entity.getCommunityId() != null) {
            Community c = iCommunityService.getById(entity.getCommunityId());
            if (c != null) {
                communityMap = java.util.Collections.singletonMap(c.getId(), c);
            }
        }
        return enrichOne(entity, communityMap);
    }

    private AddressVo enrichOne(UserAddress entity, Map<Long, Community> communityMap) {
        AddressVo vo = new AddressVo();
        BeanUtils.copyProperties(entity, vo);
        Community c = communityMap.get(entity.getCommunityId());
        if (c != null) {
            vo.setCommunityName(c.getCommunityName());
        }
        return vo;
    }
}
