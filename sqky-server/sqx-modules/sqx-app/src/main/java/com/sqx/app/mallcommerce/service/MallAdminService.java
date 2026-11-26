package com.sqx.app.mallcommerce.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mallcommerce.domain.bo.admin.*;
import com.sqx.app.mallcommerce.domain.vo.OrderDetailVo;
import com.sqx.app.mallcommerce.domain.vo.admin.*;

public interface MallAdminService {

    IPage<AdminOrderListVo> orderPage(MallOrderPageBo bo);

    OrderDetailVo orderInfo(MallOrderInfoBo bo);

    IPage<AdminAftersaleListVo> aftersalePage(AftersalePageBo bo);

    IPage<AdminProductVo> productPage(ProductPageBo bo);

    AdminProductVo productInfo(ProductInfoBo bo);

    void saveProduct(ProductSaveBo bo);

    void updateProduct(ProductUpdateBo bo);

    void deleteProduct(ProductInfoBo bo);

    IPage<AdminProductCategoryVo> categoryPage(ProductCategoryPageBo bo);

    AdminProductCategoryVo categoryInfo(ProductCategoryInfoBo bo);

    void saveCategory(ProductCategorySaveBo bo);

    void updateCategory(ProductCategoryUpdateBo bo);

    void deleteCategory(ProductCategoryInfoBo bo);

    IPage<AdminProductSkuVo> skuPage(ProductSkuPageBo bo);

    AdminProductSkuVo skuInfo(ProductSkuInfoBo bo);

    void saveSku(ProductSkuSaveBo bo);

    void updateSku(ProductSkuUpdateBo bo);

    void deleteSku(ProductSkuInfoBo bo);

    IPage<AdminCouponVo> couponPage(CouponPageBo bo);

    AdminCouponVo couponInfo(CouponInfoBo bo);

    void saveCoupon(CouponSaveBo bo);

    void updateCoupon(CouponUpdateBo bo);

    void deleteCoupon(CouponInfoBo bo);

    /** 向指定手机号用户发放一张券 */
    void grantCoupon(CouponGrantBo bo);

    IPage<AdminUserCouponVo> userCouponPage(UserCouponPageBo bo);

    /** 用户支付明细：已支付订单 + 已退款售后 */
    IPage<UserPaymentItemVo> userPaymentPage(Long userId, Long page, Long limit);
}
