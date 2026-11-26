package com.sqx.app.servicefulfillment.canteen.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.address.db.service.IUserAddressService;
import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import com.sqx.app.communitybase.community.db.service.ICommunityService;
import com.sqx.app.communitybase.community.domain.entity.Community;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.db.service.IOrderItemService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.domain.entity.OrderItem;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenDailyMenuService;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenDishService;
import com.sqx.app.servicefulfillment.canteen.db.service.ICanteenOrderService;
import com.sqx.app.servicefulfillment.canteen.domain.bo.*;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenDailyMenu;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenDish;
import com.sqx.app.servicefulfillment.canteen.domain.entity.CanteenOrder;
import com.sqx.app.servicefulfillment.canteen.domain.vo.*;
import com.sqx.app.servicefulfillment.canteen.service.CanteenService;
import com.sqx.app.servicefulfillment.domain.vo.OrderVoucherVo;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CanteenServiceImpl implements CanteenService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    /** 到店取餐核销 */
    public static final String FULFILL_PICKUP = "pickup";
    /** 送餐上门 */
    public static final String FULFILL_DELIVERY = "delivery";

    @Resource
    private ICanteenDishService iCanteenDishService;
    @Resource
    private ICanteenDailyMenuService iCanteenDailyMenuService;
    @Resource
    private ICanteenOrderService iCanteenOrderService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private IUserAddressService iUserAddressService;
    @Resource
    private IUserService iUserService;
    @Resource
    private ICommunityService iCommunityService;
    @Resource
    private NotificationTemplateService notificationTemplateService;

    @Override
    public AppPageVo<CanteenDishListVo> menu(String date, String meal, String category, Integer page, Integer pageSize, Long communityId) {
        int pageNum = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        if (communityId == null) {
            return AppPageVo.of(Collections.emptyList(), 0L, pageNum, (long) size);
        }
        String mealType = normalizeMealType(meal);
        String categoryKey = normalizeCategory(category);

        // 有日期：按每日排菜；无日期：回退菜品库（兼容旧调用）
        if (StringUtils.isNotBlank(date)) {
            return menuByDailySchedule(date, mealType, categoryKey, pageNum, size, communityId);
        }
        Page<CanteenDish> p = new Page<>(pageNum, size);
        QueryWrapper<CanteenDish> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(CanteenDish::getStatus, 1)
                .eq(CanteenDish::getCommunityId, communityId)
                .eq(StringUtils.isNotBlank(mealType), CanteenDish::getMealType, mealType)
                .eq(StringUtils.isNotBlank(categoryKey), CanteenDish::getCategory, categoryKey)
                .orderByAsc(CanteenDish::getSort)
                .orderByDesc(CanteenDish::getId);
        IPage<CanteenDish> entityPage = iCanteenDishService.page(p, qw);
        List<CanteenDishListVo> list = entityPage.getRecords().stream()
                .map(d -> toListVo(d, false))
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, (long) size);
    }

    private AppPageVo<CanteenDishListVo> menuByDailySchedule(String date, String mealType, String categoryKey,
                                                             int pageNum, int size, Long communityId) {
        LocalDate menuDate;
        try {
            menuDate = LocalDate.parse(date.trim(), DATE_FMT);
        } catch (Exception e) {
            throw new BizException("用餐日期格式不正确");
        }
        QueryWrapper<CanteenDailyMenu> mq = new QueryWrapper<>();
        mq.lambda()
                .eq(CanteenDailyMenu::getMenuDate, menuDate)
                .eq(CanteenDailyMenu::getStatus, 1)
                .eq(CanteenDailyMenu::getCommunityId, communityId)
                .eq(StringUtils.isNotBlank(mealType), CanteenDailyMenu::getMealType, mealType)
                .orderByAsc(CanteenDailyMenu::getSort)
                .orderByAsc(CanteenDailyMenu::getId);
        List<CanteenDailyMenu> schedules = iCanteenDailyMenuService.list(mq);
        if (schedules.isEmpty()) {
            return AppPageVo.of(Collections.emptyList(), 0L, pageNum, (long) size);
        }
        List<Long> dishIds = schedules.stream().map(CanteenDailyMenu::getDishId).distinct().collect(Collectors.toList());
        Map<Long, CanteenDish> dishMap = iCanteenDishService.listByIds(dishIds).stream()
                .filter(d -> Objects.equals(d.getStatus(), 1))
                .filter(d -> Objects.equals(d.getCommunityId(), communityId))
                .collect(Collectors.toMap(CanteenDish::getId, d -> d, (a, b) -> a));

        List<CanteenDishListVo> all = new ArrayList<>();
        for (CanteenDailyMenu schedule : schedules) {
            CanteenDish dish = dishMap.get(schedule.getDishId());
            if (dish == null) {
                continue;
            }
            if (StringUtils.isNotBlank(categoryKey) && !categoryKey.equals(normalizeCategory(dish.getCategory()))) {
                continue;
            }
            all.add(toListVo(dish, Objects.equals(schedule.getSoldOut(), 1)));
        }
        long total = all.size();
        int from = Math.min((pageNum - 1) * size, all.size());
        int to = Math.min(from + size, all.size());
        return AppPageVo.of(all.subList(from, to), total, pageNum, (long) size);
    }

    @Override
    public CanteenDishDetailVo dishDetail(Long id, Long userId) {
        if (id == null) {
            throw new BizException("菜品ID不能为空");
        }
        CanteenDish dish = iCanteenDishService.getById(id);
        if (dish == null || !Objects.equals(dish.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toDetailVo(dish);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResultVo createOrder(Long userId, CanteenOrderBo bo) {
        LocalDate mealDate = LocalDate.parse(bo.getMealDate(), DATE_FMT);
        String mealType = normalizeMealType(bo.getMealType());
        if (StringUtils.isBlank(mealType)) {
            throw new BizException("餐次不能为空");
        }
        Long communityId = resolveUserCommunityId(userId);
        if (communityId == null) {
            throw new BizException("请先绑定社区后再订餐");
        }
        String fulfillType = normalizeFulfillType(bo.getFulfillType());
        if (FULFILL_DELIVERY.equals(fulfillType)) {
            throw new BizException("请选择到店核销取餐");
        }
        fulfillType = FULFILL_PICKUP;
        UserAddress address = null;

        List<DishLine> lines = resolveDishLines(bo.getItems(), mealDate, mealType);
        BigDecimal goodsAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        StringBuilder summary = new StringBuilder();
        for (DishLine line : lines) {
            BigDecimal subtotal = line.price.multiply(BigDecimal.valueOf(line.quantity));
            goodsAmount = goodsAmount.add(subtotal);
            OrderItem item = new OrderItem();
            item.setProductId(line.dishId);
            item.setProductCode(line.dishCode);
            item.setProductName(line.name);
            item.setProductImage(line.image);
            item.setSpecLabel(mealType);
            item.setPrice(line.price);
            item.setQuantity(line.quantity);
            item.setSubtotal(subtotal);
            orderItems.add(item);
            if (summary.length() > 0) {
                summary.append("、");
            }
            summary.append(line.name).append("x").append(line.quantity);
        }

        BigDecimal shippingAmount = BigDecimal.ZERO;
        if (FULFILL_DELIVERY.equals(fulfillType)) {
            shippingAmount = resolveCommunityDeliveryFee(userId, address);
        }
        BigDecimal payAmount = goodsAmount.add(shippingAmount);

        String orderNo = GenUtil.genOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType("canteen");
        order.setBusinessType("canteen");
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(goodsAmount);
        order.setShippingAmount(shippingAmount);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setTotalAmount(payAmount);
        order.setPayAmount(payAmount);
        order.setRemark(bo.getRemark());
        // 支付渠道在拉起支付时写入（小程序微信 / H5 支付宝）
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(buildAddressText(address));
        }
        iMallOrderService.save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
        }
        iOrderItemService.saveBatch(orderItems);

        CanteenOrder canteenOrder = new CanteenOrder();
        canteenOrder.setOrderNo(orderNo);
        canteenOrder.setUserId(userId);
        canteenOrder.setCommunityId(communityId);
        canteenOrder.setMealDate(mealDate);
        canteenOrder.setMealType(mealType);
        canteenOrder.setFulfillType(fulfillType);
        canteenOrder.setDishSummary(summary.toString());
        canteenOrder.setVoucherStatus(0);
        iCanteenOrderService.save(canteenOrder);

        CreateOrderResultVo vo = new CreateOrderResultVo();
        vo.setOrderId(orderNo);
        vo.setGoodsAmount(goodsAmount);
        vo.setShippingAmount(shippingAmount);
        vo.setCouponAmount(BigDecimal.ZERO);
        vo.setTotalAmount(payAmount);
        vo.setPayAmount(payAmount);
        return vo;
    }

    @Override
    public CanteenDeliveryConfigVo deliveryConfig(Long userId) {
        Long communityId = resolveUserCommunityId(userId);
        CanteenDeliveryConfigVo vo = new CanteenDeliveryConfigVo();
        vo.setCommunityId(communityId);
        if (communityId == null) {
            vo.setDeliveryFee(BigDecimal.ZERO);
            return vo;
        }
        Community community = iCommunityService.getById(communityId);
        if (community == null) {
            vo.setDeliveryFee(BigDecimal.ZERO);
            return vo;
        }
        vo.setDeliveryFee(community.getCanteenDeliveryFee() == null
                ? BigDecimal.ZERO : community.getCanteenDeliveryFee());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void verify(CanteenVerifyBo bo) {
        if (StringUtils.isBlank(bo.getVoucherCode()) && StringUtils.isBlank(bo.getOrderNo())) {
            throw new BizException("核销码或订单号不能为空");
        }
        CanteenOrder canteenOrder = findCanteenOrder(bo.getVoucherCode(), bo.getOrderNo());
        if (canteenOrder == null) {
            throw new BizException("餐饮订单不存在");
        }
        if (FULFILL_DELIVERY.equals(normalizeFulfillType(canteenOrder.getFulfillType()))) {
            throw new BizException("送餐订单请使用「确认送达」");
        }
        if (Objects.equals(canteenOrder.getVoucherStatus(), 1)) {
            // 幂等：已核销视为成功，避免前端重复点击出现「成功后又失败」
            return;
        }
        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, canteenOrder.getOrderNo())
                .last("LIMIT 1"));
        if (mallOrder == null || !Objects.equals(mallOrder.getStatus(), OrderStatus.PENDING_USE.getCode())) {
            throw new BizException("订单状态不可核销");
        }

        CanteenOrder update = new CanteenOrder();
        update.setId(canteenOrder.getId());
        update.setVoucherStatus(1);
        update.setVerifiedTime(LocalDateTime.now());
        update.setVerifiedBy(StringUtils.defaultIfBlank(bo.getVerifiedBy(), "管理员"));
        iCanteenOrderService.updateById(update);

        MallOrder orderUpdate = new MallOrder();
        orderUpdate.setId(mallOrder.getId());
        orderUpdate.setStatus(OrderStatus.COMPLETED.getCode());
        orderUpdate.setConfirmTime(LocalDateTime.now());
        iMallOrderService.updateById(orderUpdate);

        notificationTemplateService.sendCanteenVerified(mallOrder.getUserId(), canteenOrder.getOrderNo(),
                canteenOrder.getVoucherCode());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirmDelivered(CanteenDeliverBo bo) {
        if (StringUtils.isBlank(bo.getOrderNo())) {
            throw new BizException("订单号不能为空");
        }
        CanteenOrder canteenOrder = findCanteenOrder(null, bo.getOrderNo());
        if (canteenOrder == null) {
            throw new BizException("餐饮订单不存在");
        }
        if (!FULFILL_DELIVERY.equals(normalizeFulfillType(canteenOrder.getFulfillType()))) {
            throw new BizException("非送餐订单，请使用核销");
        }
        if (Objects.equals(canteenOrder.getVoucherStatus(), 1)) {
            throw new BizException("该订单已送达");
        }
        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, canteenOrder.getOrderNo())
                .last("LIMIT 1"));
        if (mallOrder == null || !Objects.equals(mallOrder.getStatus(), OrderStatus.PENDING_SHIP.getCode())) {
            throw new BizException("订单状态不可确认送达");
        }

        CanteenOrder update = new CanteenOrder();
        update.setId(canteenOrder.getId());
        update.setVoucherStatus(1);
        update.setVerifiedTime(LocalDateTime.now());
        update.setVerifiedBy(StringUtils.defaultIfBlank(bo.getVerifiedBy(), "管理员"));
        iCanteenOrderService.updateById(update);

        LocalDateTime now = LocalDateTime.now();
        MallOrder orderUpdate = new MallOrder();
        orderUpdate.setId(mallOrder.getId());
        orderUpdate.setStatus(OrderStatus.COMPLETED.getCode());
        orderUpdate.setShipTime(now);
        orderUpdate.setConfirmTime(now);
        iMallOrderService.updateById(orderUpdate);

        notificationTemplateService.sendCanteenVerified(mallOrder.getUserId(), canteenOrder.getOrderNo(),
                StringUtils.defaultIfBlank(canteenOrder.getVoucherCode(), canteenOrder.getOrderNo()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onPaymentSuccess(String orderNo) {
        CanteenOrder canteenOrder = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (canteenOrder == null) {
            return;
        }
        String fulfillType = normalizeFulfillType(canteenOrder.getFulfillType());
        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));

        if (FULFILL_DELIVERY.equals(fulfillType)) {
            // 送餐：待配送，无需取餐核销码
            if (mallOrder != null) {
                MallOrder statusUpdate = new MallOrder();
                statusUpdate.setId(mallOrder.getId());
                statusUpdate.setStatus(OrderStatus.PENDING_SHIP.getCode());
                iMallOrderService.updateById(statusUpdate);
                notificationTemplateService.sendCanteenPaid(mallOrder.getUserId(), orderNo,
                        "送餐上门", canteenOrder.getDishSummary());
            }
            return;
        }

        if (StringUtils.isNotBlank(canteenOrder.getVoucherCode())) {
            return;
        }
        String voucherCode = genVoucherCode();
        LocalDateTime validUntil = canteenOrder.getMealDate().atTime(23, 59, 59);
        CanteenOrder update = new CanteenOrder();
        update.setId(canteenOrder.getId());
        update.setVoucherCode(voucherCode);
        update.setValidUntil(validUntil);
        iCanteenOrderService.updateById(update);

        if (mallOrder != null) {
            notificationTemplateService.sendCanteenPaid(mallOrder.getUserId(), orderNo, voucherCode,
                    canteenOrder.getDishSummary());
        }
    }

    @Override
    public OrderVoucherVo buildVoucher(String orderNo) {
        CanteenOrder canteenOrder = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (canteenOrder == null) {
            return null;
        }
        if (FULFILL_DELIVERY.equals(normalizeFulfillType(canteenOrder.getFulfillType()))) {
            return null;
        }
        if (StringUtils.isBlank(canteenOrder.getVoucherCode())) {
            return null;
        }
        OrderVoucherVo vo = new OrderVoucherVo();
        vo.setTypeName("食堂取餐凭证");
        vo.setProductName(canteenOrder.getDishSummary());
        vo.setVoucherNo(canteenOrder.getVoucherCode());
        vo.setValidUntil(canteenOrder.getValidUntil());
        return vo;
    }

    @Override
    public String resolveFulfillType(String orderNo) {
        CanteenOrder canteenOrder = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (canteenOrder == null) {
            return FULFILL_PICKUP;
        }
        return normalizeFulfillType(canteenOrder.getFulfillType());
    }

    @Override
    public void assertCancellable(String orderNo) {
        CanteenOrder canteenOrder = requireCanteenOrder(orderNo);
        if (Objects.equals(canteenOrder.getVoucherStatus(), 1)) {
            throw new BizException("订单已核销，无法取消");
        }
        if (Objects.equals(canteenOrder.getVoucherStatus(), 2)) {
            throw new BizException("订单已取消");
        }
        if (!isWithinCancelWindow(canteenOrder)) {
            throw new BizException("已过可取消时间，请联系食堂或客服");
        }
    }

    @Override
    public boolean canCancel(String orderNo) {
        CanteenOrder canteenOrder = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (canteenOrder == null) {
            return false;
        }
        if (Objects.equals(canteenOrder.getVoucherStatus(), 1)
                || Objects.equals(canteenOrder.getVoucherStatus(), 2)) {
            return false;
        }
        return isWithinCancelWindow(canteenOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void markCancelled(String orderNo) {
        CanteenOrder canteenOrder = requireCanteenOrder(orderNo);
        CanteenOrder update = new CanteenOrder();
        update.setId(canteenOrder.getId());
        update.setVoucherStatus(2);
        iCanteenOrderService.updateById(update);
    }

    private CanteenOrder requireCanteenOrder(String orderNo) {
        CanteenOrder canteenOrder = iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (canteenOrder == null) {
            throw new BizException("餐饮订单不存在");
        }
        return canteenOrder;
    }

    private boolean isWithinCancelWindow(CanteenOrder canteenOrder) {
        int hours = resolveCancelBeforeHours();
        LocalDateTime mealStart = resolveMealStart(canteenOrder.getMealDate(), canteenOrder.getMealType());
        return LocalDateTime.now().plusHours(hours).isBefore(mealStart)
                || LocalDateTime.now().plusHours(hours).isEqual(mealStart);
    }

    private int resolveCancelBeforeHours() {
        String raw = ConfigUtil.getConfigValueOrDefault("canteen_cancel_before_hours");
        if (StringUtils.isBlank(raw)) {
            return 2;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return 2;
        }
    }

    private LocalDateTime resolveMealStart(LocalDate mealDate, String mealType) {
        String type = StringUtils.defaultIfBlank(mealType, "lunch").toLowerCase();
        if ("breakfast".equals(type)) {
            return mealDate.atTime(7, 0);
        }
        if ("dinner".equals(type)) {
            return mealDate.atTime(17, 0);
        }
        return mealDate.atTime(11, 30);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveDish(CanteenDishSaveBo bo) {
        if (bo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        CanteenDish dish = new CanteenDish();
        BeanUtils.copyProperties(bo, dish);
        dish.setCategory(normalizeCategory(bo.getCategory()));
        dish.setMealType(normalizeMealType(bo.getMealType()));
        dish.setDishCode(StringUtils.defaultIfBlank(bo.getDishCode(), "DISH" + System.currentTimeMillis()));
        dish.setStatus(bo.getStatus() == null ? 1 : bo.getStatus());
        dish.setSort(bo.getSort() == null ? 0 : bo.getSort());
        iCanteenDishService.save(dish);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDish(CanteenDishUpdateBo bo) {
        CanteenDish existing = iCanteenDishService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        CanteenDish dish = new CanteenDish();
        BeanUtils.copyProperties(bo, dish);
        if (StringUtils.isNotBlank(bo.getCategory())) {
            dish.setCategory(normalizeCategory(bo.getCategory()));
        }
        if (StringUtils.isNotBlank(bo.getMealType())) {
            dish.setMealType(normalizeMealType(bo.getMealType()));
        }
        iCanteenDishService.updateById(dish);
    }

    @Override
    public IPage<CanteenDishVo> adminDishPage(CanteenDishPageBo bo) {
        Page<CanteenDish> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<CanteenDish> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getName()), CanteenDish::getName, bo.getName())
                .eq(StringUtils.isNotBlank(bo.getCategory()), CanteenDish::getCategory, normalizeCategory(bo.getCategory()))
                .eq(StringUtils.isNotBlank(bo.getMealType()), CanteenDish::getMealType, normalizeMealType(bo.getMealType()))
                .eq(bo.getStatus() != null, CanteenDish::getStatus, bo.getStatus())
                .eq(bo.getCommunityId() != null, CanteenDish::getCommunityId, bo.getCommunityId())
                .orderByAsc(CanteenDish::getSort)
                .orderByDesc(CanteenDish::getId);
        return iCanteenDishService.page(page, qw).convert(this::toAdminDishVo);
    }

    @Override
    public CanteenDishVo adminDishInfo(CanteenDishInfoBo bo) {
        CanteenDish dish = iCanteenDishService.getById(bo.getId());
        if (dish == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toAdminDishVo(dish);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteDish(CanteenDishInfoBo bo) {
        CanteenDish dish = iCanteenDishService.getById(bo.getId());
        if (dish == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        CanteenDish update = new CanteenDish();
        update.setId(dish.getId());
        update.setStatus(0);
        iCanteenDishService.updateById(update);
    }

    @Override
    public IPage<CanteenOrderVo> adminOrderPage(CanteenOrderPageBo bo) {
        Page<CanteenOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<CanteenOrder> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), CanteenOrder::getOrderNo, bo.getOrderNo())
                .eq(StringUtils.isNotBlank(bo.getVoucherCode()), CanteenOrder::getVoucherCode, bo.getVoucherCode())
                .eq(StringUtils.isNotBlank(bo.getMealDate()), CanteenOrder::getMealDate, bo.getMealDate())
                .eq(StringUtils.isNotBlank(bo.getMealType()), CanteenOrder::getMealType, normalizeMealType(bo.getMealType()))
                .eq(StringUtils.isNotBlank(bo.getFulfillType()), CanteenOrder::getFulfillType, normalizeFulfillType(bo.getFulfillType()))
                .eq(bo.getVoucherStatus() != null, CanteenOrder::getVoucherStatus, bo.getVoucherStatus())
                .eq(bo.getCommunityId() != null, CanteenOrder::getCommunityId, bo.getCommunityId())
                .orderByDesc(CanteenOrder::getCreateTime);
        // 核销场景：只返回已支付（待使用/已完成），排除待付款与已取消
        if (Boolean.TRUE.equals(bo.getPaidOnly())) {
            qw.apply("EXISTS (SELECT 1 FROM mall_order mo WHERE mo.order_no = canteen_order.order_no AND mo.status IN ({0}, {1}))",
                    OrderStatus.PENDING_USE.getCode(), OrderStatus.COMPLETED.getCode());
        }
        IPage<CanteenOrder> entityPage = iCanteenOrderService.page(page, qw);
        List<CanteenOrder> records = entityPage.getRecords();
        Map<String, List<OrderItem>> itemsByOrderNo = loadOrderItemsByOrderNos(
                records.stream().map(CanteenOrder::getOrderNo).filter(StringUtils::isNotBlank).collect(Collectors.toList()));
        Set<Long> dishIds = itemsByOrderNo.values().stream()
                .flatMap(List::stream)
                .map(OrderItem::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, CanteenDish> dishMap = dishIds.isEmpty()
                ? Collections.emptyMap()
                : iCanteenDishService.listByIds(dishIds).stream()
                .collect(Collectors.toMap(CanteenDish::getId, d -> d, (a, b) -> a));
        return entityPage.convert(co -> toOrderVo(co, itemsByOrderNo.get(co.getOrderNo()), dishMap));
    }

    private Map<String, List<OrderItem>> loadOrderItemsByOrderNos(List<String> orderNos) {
        if (orderNos == null || orderNos.isEmpty()) {
            return Collections.emptyMap();
        }
        List<OrderItem> items = iOrderItemService.list(new QueryWrapper<OrderItem>().lambda()
                .in(OrderItem::getOrderNo, orderNos));
        return items.stream().collect(Collectors.groupingBy(OrderItem::getOrderNo));
    }

    private CanteenOrderVo toOrderVo(CanteenOrder co, List<OrderItem> orderItems, Map<Long, CanteenDish> dishMap) {
        CanteenOrderVo vo = new CanteenOrderVo();
        BeanUtils.copyProperties(co, vo);
        vo.setFulfillType(normalizeFulfillType(co.getFulfillType()));
        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, co.getOrderNo())
                .last("LIMIT 1"));
        if (mallOrder != null) {
            vo.setOrderStatus(mallOrder.getStatus());
            vo.setOrderStatusName(OrderStatus.descOf(mallOrder.getStatus()));
            vo.setPayAmount(mallOrder.getPayAmount());
            vo.setShippingAmount(mallOrder.getShippingAmount());
            vo.setReceiverName(mallOrder.getReceiverName());
            vo.setReceiverPhone(mallOrder.getReceiverPhone());
            vo.setReceiverAddress(mallOrder.getReceiverAddress());
        }
        if (co.getUserId() != null) {
            UserEntity user = iUserService.getById(co.getUserId());
            if (user != null) {
                vo.setUserAvatar(user.getAvatar());
                vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
            }
        }
        vo.setItems(toDishItemVos(orderItems, dishMap));
        return vo;
    }

    private List<CanteenOrderVo.DishItemVo> toDishItemVos(List<OrderItem> orderItems, Map<Long, CanteenDish> dishMap) {
        if (orderItems == null || orderItems.isEmpty()) {
            return Collections.emptyList();
        }
        List<CanteenOrderVo.DishItemVo> list = new ArrayList<>();
        for (OrderItem oi : orderItems) {
            CanteenOrderVo.DishItemVo itemVo = new CanteenOrderVo.DishItemVo();
            itemVo.setProductName(oi.getProductName());
            itemVo.setQuantity(oi.getQuantity());
            itemVo.setPrice(oi.getPrice());
            String image = oi.getProductImage();
            if (StringUtils.isBlank(image) && oi.getProductId() != null && dishMap != null) {
                CanteenDish dish = dishMap.get(oi.getProductId());
                if (dish != null) {
                    image = dish.getCoverImage();
                }
            }
            itemVo.setProductImage(image);
            list.add(itemVo);
        }
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveDailyMenu(CanteenDailyMenuSaveBo bo) {
        if (bo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        LocalDate menuDate;
        try {
            menuDate = LocalDate.parse(bo.getMenuDate().trim(), DATE_FMT);
        } catch (Exception e) {
            throw new BizException("供应日期格式不正确");
        }
        String mealType = normalizeMealType(bo.getMealType());
        if (StringUtils.isBlank(mealType)) {
            throw new BizException("餐次不能为空");
        }
        CanteenDish dish = iCanteenDishService.getById(bo.getDishId());
        if (dish == null || !Objects.equals(dish.getStatus(), 1)) {
            throw new BizException("菜品不存在或已下架");
        }
        if (!Objects.equals(dish.getCommunityId(), bo.getCommunityId())) {
            throw new BizException("菜品不属于该社区");
        }
        long exists = iCanteenDailyMenuService.count(new QueryWrapper<CanteenDailyMenu>().lambda()
                .eq(CanteenDailyMenu::getMenuDate, menuDate)
                .eq(CanteenDailyMenu::getMealType, mealType)
                .eq(CanteenDailyMenu::getDishId, bo.getDishId())
                .eq(CanteenDailyMenu::getCommunityId, bo.getCommunityId()));
        if (exists > 0) {
            throw new BizException("该日期餐次已存在此菜品");
        }
        CanteenDailyMenu menu = new CanteenDailyMenu();
        menu.setCommunityId(bo.getCommunityId());
        menu.setMenuDate(menuDate);
        menu.setMealType(mealType);
        menu.setDishId(bo.getDishId());
        menu.setSoldOut(bo.getSoldOut() == null ? 0 : bo.getSoldOut());
        menu.setSort(bo.getSort() == null ? 0 : bo.getSort());
        menu.setStatus(1);
        iCanteenDailyMenuService.save(menu);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateDailyMenu(CanteenDailyMenuUpdateBo bo) {
        CanteenDailyMenu existing = iCanteenDailyMenuService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        CanteenDailyMenu update = new CanteenDailyMenu();
        update.setId(bo.getId());
        if (bo.getSoldOut() != null) {
            update.setSoldOut(bo.getSoldOut());
        }
        if (bo.getSort() != null) {
            update.setSort(bo.getSort());
        }
        if (bo.getStatus() != null) {
            update.setStatus(bo.getStatus());
        }
        iCanteenDailyMenuService.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteDailyMenu(CanteenDailyMenuInfoBo bo) {
        CanteenDailyMenu existing = iCanteenDailyMenuService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        iCanteenDailyMenuService.removeById(bo.getId());
    }

    @Override
    public IPage<CanteenDailyMenuVo> adminDailyMenuPage(CanteenDailyMenuPageBo bo) {
        Page<CanteenDailyMenu> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<CanteenDailyMenu> qw = new QueryWrapper<>();
        String mealType = normalizeMealType(bo.getMealType());
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getMenuDate()), CanteenDailyMenu::getMenuDate, bo.getMenuDate())
                .eq(StringUtils.isNotBlank(mealType), CanteenDailyMenu::getMealType, mealType)
                .eq(bo.getStatus() != null, CanteenDailyMenu::getStatus, bo.getStatus())
                .eq(bo.getCommunityId() != null, CanteenDailyMenu::getCommunityId, bo.getCommunityId())
                .orderByDesc(CanteenDailyMenu::getMenuDate)
                .orderByAsc(CanteenDailyMenu::getMealType)
                .orderByAsc(CanteenDailyMenu::getSort)
                .orderByAsc(CanteenDailyMenu::getId);
        return iCanteenDailyMenuService.page(page, qw).convert(this::toDailyMenuVo);
    }

    private CanteenOrder findCanteenOrder(String voucherCode, String orderNo) {
        if (StringUtils.isNotBlank(voucherCode)) {
            return iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                    .eq(CanteenOrder::getVoucherCode, voucherCode)
                    .last("LIMIT 1"));
        }
        return iCanteenOrderService.getOne(new QueryWrapper<CanteenOrder>().lambda()
                .eq(CanteenOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
    }

    private List<DishLine> resolveDishLines(List<CanteenOrderBo.DishLineBo> items, LocalDate mealDate, String mealType) {
        if (items == null || items.isEmpty()) {
            throw new BizException("请选择菜品");
        }
        List<DishLine> lines = new ArrayList<>();
        for (CanteenOrderBo.DishLineBo item : items) {
            if (item.getDishId() == null) {
                throw new BizException("菜品参数不正确");
            }
            CanteenDish dish = iCanteenDishService.getById(item.getDishId());
            if (dish == null || !Objects.equals(dish.getStatus(), 1)) {
                throw new BizException("菜品不存在或已下架：" + item.getDishId());
            }
            CanteenDailyMenu schedule = iCanteenDailyMenuService.getOne(new QueryWrapper<CanteenDailyMenu>().lambda()
                    .eq(CanteenDailyMenu::getMenuDate, mealDate)
                    .eq(CanteenDailyMenu::getMealType, mealType)
                    .eq(CanteenDailyMenu::getDishId, dish.getId())
                    .eq(CanteenDailyMenu::getStatus, 1)
                    .last("LIMIT 1"));
            if (schedule == null) {
                throw new BizException("菜品不在该日菜单中：" + dish.getName());
            }
            if (Objects.equals(schedule.getSoldOut(), 1)) {
                throw new BizException("菜品已售罄：" + dish.getName());
            }
            DishLine line = new DishLine();
            line.dishId = dish.getId();
            line.dishCode = dish.getDishCode();
            line.name = dish.getName();
            line.image = dish.getCoverImage();
            line.price = dish.getPrice();
            line.quantity = item.effectiveQty();
            lines.add(line);
        }
        return lines;
    }

    private String genVoucherCode() {
        return "CT" + String.format("%06d", new Random().nextInt(999999));
    }

    private String normalizeFulfillType(String fulfillType) {
        if (StringUtils.isBlank(fulfillType)) {
            return FULFILL_PICKUP;
        }
        String normalized = fulfillType.trim().toLowerCase(Locale.ROOT);
        if (FULFILL_DELIVERY.equals(normalized) || "delivery".equals(normalized) || "送餐".equals(fulfillType.trim())) {
            return FULFILL_DELIVERY;
        }
        return FULFILL_PICKUP;
    }

    private String buildAddressText(UserAddress address) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotBlank(address.getProvince())) {
            sb.append(address.getProvince());
        }
        if (StringUtils.isNotBlank(address.getCity())) {
            sb.append(address.getCity());
        }
        if (StringUtils.isNotBlank(address.getDistrict())) {
            sb.append(address.getDistrict());
        }
        if (StringUtils.isNotBlank(address.getDetailAddress())) {
            sb.append(address.getDetailAddress());
        }
        return sb.toString();
    }

    private CanteenDishListVo toListVo(CanteenDish dish, boolean soldOut) {
        CanteenDishListVo vo = new CanteenDishListVo();
        vo.setId(dish.getId());
        vo.setDishCode(dish.getDishCode());
        vo.setName(dish.getName());
        vo.setPrice(dish.getPrice());
        vo.setImage(dish.getCoverImage());
        vo.setCategory(dish.getCategory());
        vo.setTags(parseStringList(dish.getTags()));
        vo.setSoldOut(soldOut);
        return vo;
    }

    private CanteenDailyMenuVo toDailyMenuVo(CanteenDailyMenu menu) {
        CanteenDailyMenuVo vo = new CanteenDailyMenuVo();
        BeanUtils.copyProperties(menu, vo);
        CanteenDish dish = iCanteenDishService.getById(menu.getDishId());
        if (dish != null) {
            vo.setDishCode(dish.getDishCode());
            vo.setDishName(dish.getName());
            vo.setCategory(dish.getCategory());
            vo.setPrice(dish.getPrice());
            vo.setCoverImage(dish.getCoverImage());
        }
        return vo;
    }

    /** 餐次归一：中文/英文 → breakfast|lunch|dinner */
    private String normalizeMealType(String meal) {
        if (StringUtils.isBlank(meal)) {
            return null;
        }
        String raw = meal.trim();
        String lower = raw.toLowerCase();
        if ("breakfast".equals(lower) || "早餐".equals(raw)) {
            return "breakfast";
        }
        if ("lunch".equals(lower) || "午餐".equals(raw)) {
            return "lunch";
        }
        if ("dinner".equals(lower) || "晚餐".equals(raw)) {
            return "dinner";
        }
        return lower;
    }

    /** 分类归一：中文/英文 → hot|cold|staple|soup */
    private String normalizeCategory(String category) {
        if (StringUtils.isBlank(category)) {
            return null;
        }
        String raw = category.trim();
        String lower = raw.toLowerCase();
        if ("hot".equals(lower) || "热菜".equals(raw)) {
            return "hot";
        }
        if ("cold".equals(lower) || "凉菜".equals(raw)) {
            return "cold";
        }
        if ("staple".equals(lower) || "主食".equals(raw)) {
            return "staple";
        }
        if ("soup".equals(lower) || "汤品".equals(raw)) {
            return "soup";
        }
        return lower;
    }

    private CanteenDishDetailVo toDetailVo(CanteenDish dish) {
        CanteenDishDetailVo vo = new CanteenDishDetailVo();
        vo.setId(dish.getId());
        vo.setDishCode(dish.getDishCode());
        vo.setName(dish.getName());
        vo.setSubtitle(dish.getSubtitle());
        vo.setPrice(dish.getPrice());
        vo.setOriginPrice(dish.getOriginPrice());
        vo.setCoverImage(dish.getCoverImage());
        List<String> images = parseStringList(dish.getImages());
        // 仅有封面、无轮播时，详情仍要展示封面
        if (images.isEmpty() && StringUtils.isNotBlank(dish.getCoverImage())) {
            images = Collections.singletonList(dish.getCoverImage());
        }
        vo.setImages(images);
        vo.setTags(parseStringList(dish.getTags()));
        vo.setNutrition(parseNutrition(dish.getNutrition()));
        vo.setDetail(dish.getDetail());
        vo.setIsFavorite(false);
        return vo;
    }

    private CanteenDishVo toAdminDishVo(CanteenDish dish) {
        CanteenDishVo vo = new CanteenDishVo();
        BeanUtils.copyProperties(dish, vo);
        return vo;
    }

    private List<String> parseStringList(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSON.parseArray(json, String.class);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<Map<String, String>> parseNutrition(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSON.parseObject(json, new TypeReference<List<Map<String, String>>>() {
            });
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private BigDecimal resolveCommunityDeliveryFee(Long userId, UserAddress address) {
        Long communityId = null;
        if (address != null && address.getCommunityId() != null) {
            communityId = address.getCommunityId();
        }
        if (communityId == null) {
            communityId = resolveUserCommunityId(userId);
        }
        if (communityId == null) {
            throw new BizException("送餐请先绑定社区");
        }
        Community community = iCommunityService.getById(communityId);
        if (community == null) {
            throw new BizException(AppError.COMMUNITY_NOT_FOUND);
        }
        return community.getCanteenDeliveryFee() == null
                ? BigDecimal.ZERO : community.getCanteenDeliveryFee();
    }

    private Long resolveUserCommunityId(Long userId) {
        if (userId == null) {
            return null;
        }
        UserEntity user = iUserService.getById(userId);
        return user == null ? null : user.getCommunityId();
    }

    private static class DishLine {
        private Long dishId;
        private String dishCode;
        private String name;
        private String image;
        private BigDecimal price;
        private Integer quantity;
    }
}
