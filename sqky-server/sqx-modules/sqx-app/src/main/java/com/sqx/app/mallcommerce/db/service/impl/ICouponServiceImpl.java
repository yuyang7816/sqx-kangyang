package com.sqx.app.mallcommerce.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.mallcommerce.db.mapper.CouponMapper;
import com.sqx.app.mallcommerce.db.service.ICouponService;
import com.sqx.app.mallcommerce.domain.entity.Coupon;
import org.springframework.stereotype.Service;

@Service
public class ICouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {
}
