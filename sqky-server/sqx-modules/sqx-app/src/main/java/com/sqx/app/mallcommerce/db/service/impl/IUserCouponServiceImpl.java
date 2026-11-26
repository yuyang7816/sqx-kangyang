package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.UserCouponMapper;
import com.sqx.app.mallcommerce.db.service.IUserCouponService;
import com.sqx.app.mallcommerce.domain.entity.UserCoupon;
import org.springframework.stereotype.Service;

@Service
public class IUserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements IUserCouponService {
}
