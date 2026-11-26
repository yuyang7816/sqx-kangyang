package com.sqx.app.communitybase.address.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.communitybase.address.db.mapper.UserAddressMapper;
import com.sqx.app.communitybase.address.db.service.IUserAddressService;
import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import org.springframework.stereotype.Service;

@Service
public class IUserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements IUserAddressService {
}
