package com.sqx.app.mallcommerce.service;

import com.sqx.app.mallcommerce.domain.vo.CartItemVo;
import com.sqx.app.mallcommerce.domain.vo.CouponVo;

import java.util.List;

public interface CartService {

    void add(Long userId, Long productId, Long skuId, Integer qty);

    List<CartItemVo> list(Long userId);

    void update(Long userId, Long id, Integer quantity);

    void delete(Long userId, List<Long> ids);

    List<CouponVo> listCoupons(Long userId);
}
