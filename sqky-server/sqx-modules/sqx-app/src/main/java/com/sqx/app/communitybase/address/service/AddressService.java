package com.sqx.app.communitybase.address.service;

import com.sqx.app.communitybase.address.domain.bo.AddressEditBo;
import com.sqx.app.communitybase.address.domain.bo.AddressSaveBo;
import com.sqx.app.communitybase.address.domain.vo.AddressVo;
import com.sqx.app.facade.domain.vo.AppPageVo;

import java.util.List;

public interface AddressService {

    List<AddressVo> listByUser(Long userId);

    AppPageVo<AddressVo> listByUserPage(Long userId, Integer page, Integer limit);

    AddressVo getDefault(Long userId);

    void add(Long userId, AddressSaveBo bo);

    void edit(Long userId, AddressEditBo bo);

    void setDefault(Long userId, Long id);

    void delete(Long userId, Long id);
}
