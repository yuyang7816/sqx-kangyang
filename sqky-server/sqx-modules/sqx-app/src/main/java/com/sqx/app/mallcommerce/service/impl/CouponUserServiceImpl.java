package com.sqx.app.mallcommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.db.service.IUserCouponService;
import com.sqx.app.mallcommerce.domain.entity.UserCoupon;
import com.sqx.app.mallcommerce.domain.vo.CouponVo;
import com.sqx.app.mallcommerce.service.CouponUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponUserServiceImpl implements CouponUserService {

    private static final long PAGE_SIZE = 10L;

    @Resource
    private IUserCouponService iUserCouponService;

    @Override
    public AppPageVo<CouponVo> mine(Long userId, String status, Integer page, Integer limit) {
        int pageNo = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        expireIfNeeded(userId);

        QueryWrapper<UserCoupon> qw = new QueryWrapper<>();
        qw.lambda().eq(UserCoupon::getUserId, userId);
        String st = StringUtils.defaultIfBlank(status, "unused").toLowerCase();
        if ("used".equals(st)) {
            qw.lambda().eq(UserCoupon::getStatus, 2);
        } else if ("expired".equals(st)) {
            qw.lambda().eq(UserCoupon::getStatus, 3);
        } else {
            qw.lambda().eq(UserCoupon::getStatus, 1);
        }
        qw.lambda().orderByDesc(UserCoupon::getCreateTime);

        IPage<UserCoupon> entityPage = iUserCouponService.page(new Page<>(pageNo, size), qw);
        List<CouponVo> list = entityPage.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNo, size);
    }

    private void expireIfNeeded(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<UserCoupon> list = iUserCouponService.list(new QueryWrapper<UserCoupon>().lambda()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 1)
                .lt(UserCoupon::getValidEnd, now));
        for (UserCoupon coupon : list) {
            UserCoupon update = new UserCoupon();
            update.setId(coupon.getId());
            update.setStatus(3);
            iUserCouponService.updateById(update);
        }
    }

    private CouponVo toVo(UserCoupon c) {
        CouponVo vo = new CouponVo();
        vo.setId(c.getId());
        vo.setName(c.getCouponName());
        vo.setAmount(c.getAmount());
        vo.setMinOrder(c.getMinOrderAmount());
        vo.setValidUntil(c.getValidEnd());
        vo.setStatus(c.getStatus());
        vo.setOrderNo(c.getUsedOrderNo());
        return vo;
    }
}
