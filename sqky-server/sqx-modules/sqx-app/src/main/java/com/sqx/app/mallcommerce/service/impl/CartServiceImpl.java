package com.sqx.app.mallcommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.mallcommerce.db.service.ICartService;
import com.sqx.app.mallcommerce.db.service.IProductService;
import com.sqx.app.mallcommerce.db.service.IProductSkuService;
import com.sqx.app.mallcommerce.db.service.IUserCouponService;
import com.sqx.app.mallcommerce.domain.entity.Cart;
import com.sqx.app.mallcommerce.domain.entity.Product;
import com.sqx.app.mallcommerce.domain.entity.ProductSku;
import com.sqx.app.mallcommerce.domain.entity.UserCoupon;
import com.sqx.app.mallcommerce.domain.vo.CartItemVo;
import com.sqx.app.mallcommerce.domain.vo.CouponVo;
import com.sqx.app.mallcommerce.service.CartService;
import com.sqx.common.core.exception.BizException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Resource
    private ICartService iCartService;
    @Resource
    private IProductService iProductService;
    @Resource
    private IProductSkuService iProductSkuService;
    @Resource
    private IUserCouponService iUserCouponService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void add(Long userId, Long productId, Long skuId, Integer qty) {
        if (productId == null || qty == null || qty < 1) {
            throw new BizException("参数不正确");
        }
        Product product = iProductService.getById(productId);
        if (product == null || !Objects.equals(product.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ProductSku sku = null;
        if (skuId != null) {
            sku = iProductSkuService.getById(skuId);
            if (sku == null || !Objects.equals(sku.getProductId(), productId)) {
                throw new BizException("商品规格不存在");
            }
        }
        Cart existing = iCartService.getOne(new QueryWrapper<Cart>().lambda()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId)
                .eq(skuId != null, Cart::getSkuId, skuId)
                .isNull(skuId == null, Cart::getSkuId)
                .last("LIMIT 1"));
        if (existing != null) {
            Cart update = new Cart();
            update.setId(existing.getId());
            update.setQuantity(existing.getQuantity() + qty);
            iCartService.updateById(update);
            return;
        }
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setProductCode(product.getProductCode());
        cart.setProductName(product.getName());
        cart.setProductImage(product.getCoverImage());
        cart.setQuantity(qty);
        cart.setChecked(1);
        if (sku != null) {
            cart.setSkuId(sku.getId());
            cart.setSkuCode(sku.getSkuCode());
            cart.setSpecLabel(sku.getSpecLabel());
            cart.setPrice(sku.getPrice());
        } else {
            cart.setPrice(product.getPrice());
        }
        iCartService.save(cart);
    }

    @Override
    public List<CartItemVo> list(Long userId) {
        List<Cart> carts = iCartService.list(new QueryWrapper<Cart>().lambda()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getUpdateTime));
        return carts.stream().map(this::toVo).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Long userId, Long id, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new BizException("数量不正确");
        }
        Cart cart = getOwnedCart(userId, id);
        Cart update = new Cart();
        update.setId(cart.getId());
        update.setQuantity(quantity);
        iCartService.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(Long userId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        iCartService.remove(new QueryWrapper<Cart>().lambda()
                .eq(Cart::getUserId, userId)
                .in(Cart::getId, ids));
    }

    @Override
    public List<CouponVo> listCoupons(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<UserCoupon> coupons = iUserCouponService.list(new QueryWrapper<UserCoupon>().lambda()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 1)
                .le(UserCoupon::getValidStart, now)
                .ge(UserCoupon::getValidEnd, now)
                .orderByDesc(UserCoupon::getAmount));
        if (coupons.isEmpty()) {
            return Collections.emptyList();
        }
        return coupons.stream().map(c -> {
            CouponVo vo = new CouponVo();
            vo.setId(c.getId());
            vo.setName(c.getCouponName());
            vo.setAmount(c.getAmount());
            vo.setMinOrder(c.getMinOrderAmount());
            vo.setValidUntil(c.getValidEnd());
            return vo;
        }).collect(Collectors.toList());
    }

    private Cart getOwnedCart(Long userId, Long id) {
        Cart cart = iCartService.getById(id);
        if (cart == null || !userId.equals(cart.getUserId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return cart;
    }

    private CartItemVo toVo(Cart cart) {
        CartItemVo vo = new CartItemVo();
        vo.setId(cart.getId());
        vo.setName(cart.getProductName());
        vo.setImage(cart.getProductImage());
        vo.setSku(cart.getSpecLabel());
        vo.setPrice(cart.getPrice());
        vo.setQuantity(cart.getQuantity());
        vo.setProductId(cart.getProductId());
        vo.setSkuId(cart.getSkuId());
        return vo;
    }
}
