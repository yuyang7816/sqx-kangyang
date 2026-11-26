package com.sqx.app.mallcommerce.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.mallcommerce.db.service.*;
import com.sqx.app.mallcommerce.domain.bo.admin.*;
import com.sqx.app.mallcommerce.domain.entity.*;
import com.sqx.app.mallcommerce.domain.vo.OrderDetailVo;
import com.sqx.app.mallcommerce.domain.vo.admin.*;
import com.sqx.app.mallcommerce.enums.AftersaleStatus;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.mallcommerce.service.MallAdminService;
import com.sqx.app.mallcommerce.service.OrderService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MallAdminServiceImpl implements MallAdminService {

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IAftersaleOrderService iAftersaleOrderService;
    @Resource
    private IProductService iProductService;
    @Resource
    private IProductCategoryService iProductCategoryService;
    @Resource
    private IProductSkuService iProductSkuService;
    @Resource
    private ICouponService iCouponService;
    @Resource
    private IUserCouponService iUserCouponService;
    @Resource
    private IUserService iUserService;
    @Resource
    private OrderService orderService;

    @Override
    public IPage<AdminOrderListVo> orderPage(MallOrderPageBo bo) {
        Page<MallOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<MallOrder> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), MallOrder::getOrderNo, bo.getOrderNo())
                .eq(StringUtils.isNotBlank(bo.getOrderType()), MallOrder::getOrderType, bo.getOrderType())
                .eq(Objects.nonNull(bo.getStatus()), MallOrder::getStatus, bo.getStatus())
                .orderByDesc(MallOrder::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<Long> userIds = findUserIdsByPhone(bo.getUserPhone());
            if (userIds.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(MallOrder::getUserId, userIds);
        }
        return iMallOrderService.page(page, qw).convert(this::toOrderListVo);
    }

    @Override
    public OrderDetailVo orderInfo(MallOrderInfoBo bo) {
        if (StringUtils.isBlank(bo.getOrderNo())) {
            throw new BizException("订单号不能为空");
        }
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, bo.getOrderNo())
                .last("LIMIT 1"));
        if (order == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return orderService.detail(order.getUserId(), order.getOrderNo());
    }

    @Override
    public IPage<AdminAftersaleListVo> aftersalePage(AftersalePageBo bo) {
        Page<AftersaleOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<AftersaleOrder> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getAftersaleNo()), AftersaleOrder::getAftersaleNo, bo.getAftersaleNo())
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), AftersaleOrder::getOrderNo, bo.getOrderNo())
                .eq(StringUtils.isNotBlank(bo.getStatus()), AftersaleOrder::getStatus, bo.getStatus())
                .orderByDesc(AftersaleOrder::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<Long> userIds = findUserIdsByPhone(bo.getUserPhone());
            if (userIds.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(AftersaleOrder::getUserId, userIds);
        }
        return iAftersaleOrderService.page(page, qw).convert(this::toAftersaleListVo);
    }

    @Override
    public IPage<AdminProductVo> productPage(ProductPageBo bo) {
        Page<Product> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Product> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getProductCode()), Product::getProductCode, bo.getProductCode())
                .like(StringUtils.isNotBlank(bo.getName()), Product::getName, bo.getName())
                .eq(StringUtils.isNotBlank(bo.getCategoryCode()), Product::getCategoryCode, bo.getCategoryCode())
                .eq(Objects.nonNull(bo.getStatus()), Product::getStatus, bo.getStatus())
                .orderByDesc(Product::getCreateTime);
        return iProductService.page(page, qw).convert(this::toProductVo);
    }

    @Override
    public AdminProductVo productInfo(ProductInfoBo bo) {
        Product entity = requireProduct(bo.getId());
        return toProductVo(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveProduct(ProductSaveBo bo) {
        if (StringUtils.isBlank(bo.getProductCode())) {
            bo.setProductCode("P" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        validateProductSave(bo);
        long exists = iProductService.count(new QueryWrapper<Product>().lambda()
                .eq(Product::getProductCode, bo.getProductCode()));
        if (exists > 0) {
            throw new BizException("商品编码已存在");
        }
        Product entity = new Product();
        BeanUtils.copyProperties(bo, entity);
        entity.setSold(0);
        if (entity.getStock() == null) {
            entity.setStock(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iProductService.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateProduct(ProductUpdateBo bo) {
        requireProduct(bo.getId());
        validateProductSave(bo);
        Product entity = new Product();
        BeanUtils.copyProperties(bo, entity);
        iProductService.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteProduct(ProductInfoBo bo) {
        requireProduct(bo.getId());
        iProductService.removeById(bo.getId());
    }

    @Override
    public IPage<AdminProductCategoryVo> categoryPage(ProductCategoryPageBo bo) {
        Page<ProductCategory> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<ProductCategory> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getCategoryCode()), ProductCategory::getCategoryCode, bo.getCategoryCode())
                .like(StringUtils.isNotBlank(bo.getCategoryName()), ProductCategory::getCategoryName, bo.getCategoryName())
                .eq(Objects.nonNull(bo.getStatus()), ProductCategory::getStatus, bo.getStatus())
                .orderByAsc(ProductCategory::getSort);
        return iProductCategoryService.page(page, qw).convert(this::toCategoryVo);
    }

    @Override
    public AdminProductCategoryVo categoryInfo(ProductCategoryInfoBo bo) {
        return toCategoryVo(requireCategory(bo.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveCategory(ProductCategorySaveBo bo) {
        if (StringUtils.isBlank(bo.getCategoryName())) {
            throw new BizException("分类名称不能为空");
        }
        if (StringUtils.isBlank(bo.getCategoryCode())) {
            bo.setCategoryCode("C" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        long exists = iProductCategoryService.count(new QueryWrapper<ProductCategory>().lambda()
                .eq(ProductCategory::getCategoryCode, bo.getCategoryCode()));
        if (exists > 0) {
            throw new BizException("分类编码已存在");
        }
        ProductCategory entity = new ProductCategory();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        iProductCategoryService.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateCategory(ProductCategoryUpdateBo bo) {
        requireCategory(bo.getId());
        ProductCategory entity = new ProductCategory();
        BeanUtils.copyProperties(bo, entity);
        iProductCategoryService.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteCategory(ProductCategoryInfoBo bo) {
        requireCategory(bo.getId());
        iProductCategoryService.removeById(bo.getId());
    }

    @Override
    public IPage<AdminProductSkuVo> skuPage(ProductSkuPageBo bo) {
        Page<ProductSku> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<ProductSku> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getProductCode()), ProductSku::getProductCode, bo.getProductCode())
                .eq(StringUtils.isNotBlank(bo.getSkuCode()), ProductSku::getSkuCode, bo.getSkuCode())
                .orderByAsc(ProductSku::getPrice);
        return iProductSkuService.page(page, qw).convert(this::toSkuVo);
    }

    @Override
    public AdminProductSkuVo skuInfo(ProductSkuInfoBo bo) {
        return toSkuVo(requireSku(bo.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveSku(ProductSkuSaveBo bo) {
        if (StringUtils.isBlank(bo.getProductCode())) {
            throw new BizException("请选择关联商品");
        }
        Product product = iProductService.getOne(new QueryWrapper<Product>().lambda()
                .eq(Product::getProductCode, bo.getProductCode())
                .last("LIMIT 1"));
        if (product == null) {
            throw new BizException("关联商品不存在");
        }
        if (StringUtils.isBlank(bo.getSkuCode())) {
            bo.setSkuCode("SKU" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        long exists = iProductSkuService.count(new QueryWrapper<ProductSku>().lambda()
                .eq(ProductSku::getSkuCode, bo.getSkuCode()));
        if (exists > 0) {
            throw new BizException("SKU编码已存在");
        }
        ProductSku entity = new ProductSku();
        BeanUtils.copyProperties(bo, entity);
        entity.setProductId(product.getId());
        entity.setProductCode(product.getProductCode());
        if (entity.getStock() == null) {
            entity.setStock(0);
        }
        iProductSkuService.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateSku(ProductSkuUpdateBo bo) {
        requireSku(bo.getId());
        ProductSku entity = new ProductSku();
        BeanUtils.copyProperties(bo, entity);
        iProductSkuService.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteSku(ProductSkuInfoBo bo) {
        requireSku(bo.getId());
        iProductSkuService.removeById(bo.getId());
    }

    @Override
    public IPage<AdminCouponVo> couponPage(CouponPageBo bo) {
        Page<Coupon> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Coupon> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getCouponCode()), Coupon::getCouponCode, bo.getCouponCode())
                .like(StringUtils.isNotBlank(bo.getName()), Coupon::getName, bo.getName())
                .eq(Objects.nonNull(bo.getStatus()), Coupon::getStatus, bo.getStatus())
                .orderByDesc(Coupon::getCreateTime);
        return iCouponService.page(page, qw).convert(this::toCouponVo);
    }

    @Override
    public AdminCouponVo couponInfo(CouponInfoBo bo) {
        return toCouponVo(requireCoupon(bo.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveCoupon(CouponSaveBo bo) {
        if (StringUtils.isBlank(bo.getCouponCode()) || StringUtils.isBlank(bo.getName())) {
            throw new BizException("优惠券编码与名称不能为空");
        }
        long exists = iCouponService.count(new QueryWrapper<Coupon>().lambda()
                .eq(Coupon::getCouponCode, bo.getCouponCode()));
        if (exists > 0) {
            throw new BizException("优惠券编码已存在");
        }
        Coupon entity = new Coupon();
        BeanUtils.copyProperties(bo, entity);
        entity.setUsedCount(0);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getTotalCount() == null) {
            entity.setTotalCount(0);
        }
        iCouponService.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateCoupon(CouponUpdateBo bo) {
        requireCoupon(bo.getId());
        Coupon entity = new Coupon();
        BeanUtils.copyProperties(bo, entity);
        iCouponService.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteCoupon(CouponInfoBo bo) {
        requireCoupon(bo.getId());
        iCouponService.removeById(bo.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void grantCoupon(CouponGrantBo bo) {
        Coupon coupon = requireCoupon(bo.getCouponId());
        if (!Objects.equals(coupon.getStatus(), 1)) {
            throw new BizException("优惠券已停用，无法发放");
        }
        UserEntity user = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getPhone, bo.getUserPhone())
                .last("LIMIT 1"));
        if (user == null) {
            throw new BizException("用户不存在：" + bo.getUserPhone());
        }
        if (coupon.getTotalCount() != null && coupon.getTotalCount() > 0) {
            long issued = iUserCouponService.count(new QueryWrapper<UserCoupon>().lambda()
                    .eq(UserCoupon::getCouponId, coupon.getId()));
            if (issued >= coupon.getTotalCount()) {
                throw new BizException("优惠券发放已达总量上限");
            }
        }
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(user.getUserId());
        userCoupon.setCouponId(coupon.getId());
        userCoupon.setCouponCode(coupon.getCouponCode());
        userCoupon.setCouponName(coupon.getName());
        userCoupon.setAmount(coupon.getAmount());
        userCoupon.setMinOrderAmount(coupon.getMinOrderAmount());
        userCoupon.setValidStart(coupon.getValidStart());
        userCoupon.setValidEnd(coupon.getValidEnd());
        userCoupon.setStatus(1);
        iUserCouponService.save(userCoupon);
    }

    @Override
    public IPage<AdminUserCouponVo> userCouponPage(UserCouponPageBo bo) {
        Page<UserCoupon> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<UserCoupon> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getCouponCode()), UserCoupon::getCouponCode, bo.getCouponCode())
                .like(StringUtils.isNotBlank(bo.getCouponName()), UserCoupon::getCouponName, bo.getCouponName())
                .eq(Objects.nonNull(bo.getStatus()), UserCoupon::getStatus, bo.getStatus())
                .orderByDesc(UserCoupon::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<Long> userIds = findUserIdsByPhone(bo.getUserPhone());
            if (userIds.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(UserCoupon::getUserId, userIds);
        }
        return iUserCouponService.page(page, qw).convert(this::toUserCouponVo);
    }

    private List<Long> findUserIdsByPhone(String phone) {
        return iUserService.list(new QueryWrapper<UserEntity>().lambda()
                        .like(UserEntity::getPhone, phone))
                .stream()
                .map(UserEntity::getUserId)
                .collect(Collectors.toList());
    }

    private AdminOrderListVo toOrderListVo(MallOrder order) {
        AdminOrderListVo vo = new AdminOrderListVo();
        vo.setOrderNo(order.getOrderNo());
        vo.setOrderType(order.getOrderType());
        vo.setStatus(order.getStatus());
        vo.setStatusName(OrderStatus.descOf(order.getStatus()));
        vo.setReceiverName(order.getReceiverName());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setPayTime(order.getPayTime());
        vo.setCreateTime(order.getCreateTime());
        UserEntity user = iUserService.getById(order.getUserId());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    private AdminAftersaleListVo toAftersaleListVo(AftersaleOrder entity) {
        AdminAftersaleListVo vo = new AdminAftersaleListVo();
        vo.setId(entity.getId());
        vo.setAftersaleNo(entity.getAftersaleNo());
        vo.setOrderNo(entity.getOrderNo());
        vo.setAftersaleType(entity.getAftersaleType());
        vo.setReason(entity.getReason());
        vo.setStatus(entity.getStatus());
        vo.setStatusName(AftersaleStatus.descOf(entity.getStatus()));
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setReturnTrackingNo(entity.getReturnTrackingNo());
        vo.setAftersaleTypeName(aftersaleTypeLabel(entity.getAftersaleType()));
        vo.setCreateTime(entity.getCreateTime());
        UserEntity user = iUserService.getById(entity.getUserId());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    private AdminProductVo toProductVo(Product entity) {
        AdminProductVo vo = new AdminProductVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private AdminProductCategoryVo toCategoryVo(ProductCategory entity) {
        AdminProductCategoryVo vo = new AdminProductCategoryVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private AdminProductSkuVo toSkuVo(ProductSku entity) {
        AdminProductSkuVo vo = new AdminProductSkuVo();
        BeanUtils.copyProperties(entity, vo);
        Product product = iProductService.getById(entity.getProductId());
        if (product != null) {
            vo.setProductName(product.getName());
        }
        return vo;
    }

    private AdminCouponVo toCouponVo(Coupon entity) {
        AdminCouponVo vo = new AdminCouponVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private AdminUserCouponVo toUserCouponVo(UserCoupon entity) {
        AdminUserCouponVo vo = new AdminUserCouponVo();
        vo.setId(entity.getId());
        vo.setCouponCode(entity.getCouponCode());
        vo.setCouponName(entity.getCouponName());
        vo.setAmount(entity.getAmount());
        vo.setStatus(entity.getStatus());
        vo.setValidStart(entity.getValidStart());
        vo.setValidEnd(entity.getValidEnd());
        vo.setCreateTime(entity.getCreateTime());
        UserEntity user = iUserService.getById(entity.getUserId());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    @Override
    public IPage<UserPaymentItemVo> userPaymentPage(Long userId, Long page, Long limit) {
        if (userId == null) {
            throw new BizException("用户id不能为空");
        }
        long pageNum = page == null || page < 1 ? 1L : page;
        long pageSize = limit == null || limit < 1 ? 10L : limit;

        List<MallOrder> paidOrders = iMallOrderService.list(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getUserId, userId)
                .isNotNull(MallOrder::getPayTime)
                .orderByDesc(MallOrder::getPayTime));

        List<AftersaleOrder> refunds = iAftersaleOrderService.list(new QueryWrapper<AftersaleOrder>().lambda()
                .eq(AftersaleOrder::getUserId, userId)
                .eq(AftersaleOrder::getStatus, AftersaleStatus.REFUNDED.getCode())
                .orderByDesc(AftersaleOrder::getUpdateTime));

        Map<String, MallOrder> orderByNo = paidOrders.stream()
                .filter(o -> StringUtils.isNotBlank(o.getOrderNo()))
                .collect(Collectors.toMap(MallOrder::getOrderNo, o -> o, (a, b) -> a));
        // 退款关联订单金额可能不在 paidOrders 中（极端情况），再补查
        Set<String> missingOrderNos = refunds.stream()
                .map(AftersaleOrder::getOrderNo)
                .filter(StringUtils::isNotBlank)
                .filter(no -> !orderByNo.containsKey(no))
                .collect(Collectors.toSet());
        if (!missingOrderNos.isEmpty()) {
            iMallOrderService.list(new QueryWrapper<MallOrder>().lambda()
                            .in(MallOrder::getOrderNo, missingOrderNos))
                    .forEach(o -> orderByNo.putIfAbsent(o.getOrderNo(), o));
        }

        List<UserPaymentItemVo> all = new ArrayList<>();
        for (MallOrder order : paidOrders) {
            UserPaymentItemVo item = new UserPaymentItemVo();
            item.setItemType("pay");
            item.setItemTypeName("支付成功");
            item.setOrderNo(order.getOrderNo());
            item.setOrderType(order.getOrderType());
            item.setPayMethod(order.getPayMethod());
            item.setAmount(order.getPayAmount());
            item.setStatusName(OrderStatus.descOf(order.getStatus()));
            item.setTitle("订单支付 · " + orderTypeLabel(order.getOrderType()));
            item.setPayTradeNo(order.getPayTradeNo());
            item.setOccurTime(order.getPayTime());
            all.add(item);
        }
        for (AftersaleOrder aftersale : refunds) {
            MallOrder order = orderByNo.get(aftersale.getOrderNo());
            UserPaymentItemVo item = new UserPaymentItemVo();
            item.setItemType("refund");
            item.setItemTypeName("退款");
            item.setOrderNo(aftersale.getOrderNo());
            item.setAftersaleNo(aftersale.getAftersaleNo());
            item.setOrderType(order != null ? order.getOrderType() : null);
            item.setPayMethod(order != null ? order.getPayMethod() : null);
            item.setAmount(order != null ? order.getPayAmount() : null);
            item.setStatusName(AftersaleStatus.REFUNDED.getDesc());
            item.setTitle("售后退款 · " + aftersaleTypeLabel(aftersale.getAftersaleType()));
            item.setPayTradeNo(order != null ? order.getPayTradeNo() : null);
            item.setOccurTime(aftersale.getUpdateTime() != null ? aftersale.getUpdateTime() : aftersale.getCreateTime());
            all.add(item);
        }

        all.sort((a, b) -> {
            if (a.getOccurTime() == null && b.getOccurTime() == null) return 0;
            if (a.getOccurTime() == null) return 1;
            if (b.getOccurTime() == null) return -1;
            return b.getOccurTime().compareTo(a.getOccurTime());
        });

        long total = all.size();
        int from = (int) Math.min((pageNum - 1) * pageSize, total);
        int to = (int) Math.min(from + pageSize, total);
        List<UserPaymentItemVo> records = all.subList(from, to);

        Page<UserPaymentItemVo> result = new Page<>(pageNum, pageSize, total);
        result.setRecords(records);
        return result;
    }

    private Product requireProduct(Long id) {
        if (id == null) {
            throw new BizException("商品ID不能为空");
        }
        Product entity = iProductService.getById(id);
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return entity;
    }

    private ProductCategory requireCategory(Long id) {
        if (id == null) {
            throw new BizException("分类ID不能为空");
        }
        ProductCategory entity = iProductCategoryService.getById(id);
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return entity;
    }

    private ProductSku requireSku(Long id) {
        if (id == null) {
            throw new BizException("SKU ID不能为空");
        }
        ProductSku entity = iProductSkuService.getById(id);
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return entity;
    }

    private Coupon requireCoupon(Long id) {
        if (id == null) {
            throw new BizException("优惠券ID不能为空");
        }
        Coupon entity = iCouponService.getById(id);
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return entity;
    }

    private void validateProductSave(ProductSaveBo bo) {
        if (StringUtils.isBlank(bo.getProductCode()) || StringUtils.isBlank(bo.getName())) {
            throw new BizException("商品编码与名称不能为空");
        }
    }

    private static String aftersaleTypeLabel(String type) {
        if ("refund_only".equals(type)) {
            return "仅退款";
        }
        if ("refund_return".equals(type)) {
            return "退货退款";
        }
        return StringUtils.defaultIfBlank(type, "售后");
    }

    private static String orderTypeLabel(String type) {
        if (StringUtils.isBlank(type)) {
            return "订单";
        }
        switch (type) {
            case "product":
                return "商城商品";
            case "mall":
                return "商城";
            case "canteen":
                return "食堂订餐";
            case "service":
                return "上门服务";
            case "groupbuy":
                return "拼团";
            case "seckill":
                return "秒杀";
            case "wallet":
                return "钱包充值";
            case "vip":
                return "会员";
            case "recharge":
                return "充值";
            case "consultation":
                return "问诊";
            default:
                return type;
        }
    }
}
