package com.sqx.app.mallcommerce.service;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.vo.CouponVo;

public interface CouponUserService {

    /**
     * @param status unused|used|expired
     */
    AppPageVo<CouponVo> mine(Long userId, String status, Integer page, Integer limit);
}
