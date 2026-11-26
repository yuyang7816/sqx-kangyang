package com.sqx.app.marketing.member.service;

import com.sqx.app.mallcommerce.domain.entity.MallOrder;

/** 订单确认后成长值/积分发放 */
public interface MemberGrowthService {

    void grantOnOrderConfirm(MallOrder order);
}
