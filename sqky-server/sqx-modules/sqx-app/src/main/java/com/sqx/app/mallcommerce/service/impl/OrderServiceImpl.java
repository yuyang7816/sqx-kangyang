package com.sqx.app.mallcommerce.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.enums.ClientEnum;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.utils.RequestUtil;
import com.sqx.app.communitybase.address.db.service.IUserAddressService;
import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.mallcommerce.db.service.*;
import com.sqx.app.mallcommerce.domain.bo.CreateOrderBo;
import com.sqx.app.mallcommerce.domain.bo.OrderShipBo;
import com.sqx.app.mallcommerce.domain.entity.*;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.mallcommerce.domain.vo.LogisticsVo;
import com.sqx.app.mallcommerce.domain.vo.OrderDetailVo;
import com.sqx.app.mallcommerce.domain.vo.OrderListVo;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.mallcommerce.pay.OrderPayNotifyService;
import com.sqx.app.mallcommerce.service.OrderService;
import com.sqx.app.servicefulfillment.canteen.domain.bo.CanteenOrderBo;
import com.sqx.app.servicefulfillment.canteen.service.CanteenService;
import com.sqx.app.servicefulfillment.service.domain.bo.ServiceBookBo;
import com.sqx.app.servicefulfillment.service.service.ServiceBookingBizService;
import com.sqx.app.marketing.groupbuy.service.GroupBuyService;
import com.sqx.app.marketing.member.service.MemberGrowthService;
import com.sqx.app.referral.commission.service.MallReferralCommissionService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.channel.wechat.service.WxPayReadinessChecker;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.pay.enums.PayScene;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.notify.PayNotifyUrlUtil;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.pay.utils.PayMethodUtils;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private static final long PAGE_SIZE = 10L;
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("8.00");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99.00");
    /** 商城/食堂待支付超时取消配置键（分钟） */
    private static final String CONFIG_ORDER_TIMEOUT = "biz_order_timeout";
    private static final int DEFAULT_ORDER_TIMEOUT_MINUTES = 30;
    private static final List<String> UNPAID_TIMEOUT_ORDER_TYPES = Arrays.asList("product", "mall", "canteen");

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Lazy
    @Resource
    private OrderService self;

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private ICartService iCartService;
    @Resource
    private IProductService iProductService;
    @Resource
    private IProductSkuService iProductSkuService;
    @Resource
    private IUserCouponService iUserCouponService;
    @Resource
    private IUserAddressService iUserAddressService;
    @Resource
    private ILogisticsService iLogisticsService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPayService iPayService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private CanteenService canteenService;
    @Resource
    private ServiceBookingBizService serviceBookingBizService;
    @Resource
    private ConsultationService consultationService;
    @Resource
    private GroupBuyService groupBuyService;
    @Resource
    private MemberGrowthService memberGrowthService;
    @Resource
    private MallReferralCommissionService mallReferralCommissionService;
    @Resource
    private OrderPayNotifyService orderPayNotifyService;
    @Resource
    private WxPayReadinessChecker wxPayReadinessChecker;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;

    @Value("${spring.profiles.active:}")
    private String activeProfiles;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResultVo create(Long userId, CreateOrderBo bo) {
        String orderType = StringUtils.defaultIfBlank(bo.getType(), "product");
        if ("canteen".equals(orderType)) {
            return createCanteenViaBo(userId, bo);
        }
        if ("service".equals(orderType)) {
            return createServiceViaBo(userId, bo);
        }
        if ("groupbuy".equals(orderType)) {
            return groupBuyService.createOrderFromBo(userId, bo);
        }
        if ("seckill".equals(orderType)) {
            return groupBuyService.createSeckillOrderFromBo(userId, bo);
        }
        List<LineItem> lineItems = resolveLineItems(userId, bo);
        if (lineItems.isEmpty()) {
            throw new BizException("订单商品不能为空");
        }
        UserAddress address = resolveAddress(userId, bo.getAddressId());
        String businessType = resolveBusinessType(orderType);

        BigDecimal goodsAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (LineItem line : lineItems) {
            BigDecimal subtotal = line.price.multiply(BigDecimal.valueOf(line.quantity));
            goodsAmount = goodsAmount.add(subtotal);
            OrderItem item = new OrderItem();
            item.setProductId(line.productId);
            item.setProductCode(line.productCode);
            item.setSkuId(line.skuId);
            item.setSkuCode(line.skuCode);
            item.setProductName(line.productName);
            item.setProductImage(line.productImage);
            item.setSpecLabel(line.specLabel);
            item.setPrice(line.price);
            item.setQuantity(line.quantity);
            item.setSubtotal(subtotal);
            orderItems.add(item);
        }

        BigDecimal shippingAmount = calcShipping(goodsAmount, orderType);
        UserCoupon userCoupon = resolveCoupon(userId, bo.getCouponId(), goodsAmount);
        BigDecimal couponAmount = userCoupon == null ? BigDecimal.ZERO : userCoupon.getAmount();
        BigDecimal totalAmount = goodsAmount.add(shippingAmount).subtract(couponAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        String orderNo = GenUtil.genOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(orderType);
        order.setBusinessType(businessType);
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(goodsAmount);
        order.setShippingAmount(shippingAmount);
        order.setCouponAmount(couponAmount);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setRemark(bo.getRemark());
        order.setPayMethod("wxpay");
        if (userCoupon != null) {
            order.setUserCouponId(userCoupon.getId());
            order.setCouponName(userCoupon.getCouponName());
        }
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

        if (bo.getCartIds() != null && !bo.getCartIds().isEmpty()) {
            iCartService.remove(new QueryWrapper<Cart>().lambda()
                    .eq(Cart::getUserId, userId)
                    .in(Cart::getId, bo.getCartIds()));
        }

        CreateOrderResultVo vo = new CreateOrderResultVo();
        vo.setOrderId(orderNo);
        vo.setGoodsAmount(goodsAmount);
        vo.setShippingAmount(shippingAmount);
        vo.setCouponAmount(couponAmount);
        vo.setTotalAmount(totalAmount);
        vo.setPayAmount(totalAmount);
        return vo;
    }

    @Override
    public Map<String, Object> wxpay(Long userId, String orderId, String payScene, String tradeType) {
        MallOrder order = getOwnedOrder(userId, orderId);
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            throw new BizException("订单状态不可支付");
        }
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        PayScene scene = resolvePayScene(payScene, tradeType);
        String wxTradeType = scene.getTradeType();
        wxPayReadinessChecker.assertReadyByPayScene(scene);
        try {
            markPayMethod(order.getId(), "wxpay");
            String openId = resolveWxOpenId(scene, user);
            UnifiedPayRequest request = buildPayRequest(order, openId, "wx", wxTradeType, scene, null);
            String resp = iPayService.unifiedPay(request);
            if (StringUtils.isBlank(resp)) {
                return Collections.emptyMap();
            }
            return JSONObject.parseObject(resp, new TypeReference<Map<String, Object>>() {
            });
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信支付失败, orderNo={}, payScene={}, tradeType={}", orderId, scene.getCode(), wxTradeType, e);
            throw new BizException("支付失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> alipay(Long userId, String orderId, String returnUrl, String payScene) {
        MallOrder order = getOwnedOrder(userId, orderId);
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            throw new BizException("订单状态不可支付");
        }
        String tradeType = resolveAliTradeType(payScene);
        try {
            markPayMethod(order.getId(), "alipay");
            UnifiedPayRequest request = buildPayRequest(order, null, "ali", tradeType, null, returnUrl);
            String resp = iPayService.unifiedPay(request);
            Map<String, Object> result = new HashMap<>();
            if (Objects.equals(PayTradeType.APP.getCode(), tradeType)) {
                result.put("orderInfo", resp);
            } else {
                result.put("payHtml", resp);
            }
            result.put("orderId", order.getOrderNo());
            result.put("payScene", Objects.equals(PayTradeType.APP.getCode(), tradeType) ? "app" : "h5");
            return result;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("支付宝支付失败, orderNo={}, payScene={}", orderId, payScene, e);
            throw new BizException("支付失败：" + e.getMessage());
        }
    }

    /** payScene=app → APP；其余默认 H5 WAP */
    private String resolveAliTradeType(String payScene) {
        if (StringUtils.isBlank(payScene)) {
            return PayTradeType.H5.getCode();
        }
        String normalized = payScene.trim().toLowerCase(Locale.ROOT);
        if ("app".equals(normalized)) {
            return PayTradeType.APP.getCode();
        }
        return PayTradeType.H5.getCode();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void walletPay(Long userId, String orderId) {
        MallOrder order = getOwnedOrder(userId, orderId);
        if ("wallet".equals(order.getOrderType()) || "wallet".equals(order.getBusinessType())) {
            throw new BizException("零钱充值请使用微信或支付宝支付");
        }
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            throw new BizException("订单状态不可支付");
        }
        BigDecimal amount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            orderPayNotifyService.handlePaymentSuccess("wallet", order.getOrderNo(), "WALLET_FREE");
            return;
        }
        UserWallet wallet = iUserWalletService.getOne(new QueryWrapper<UserWallet>().lambda()
                .eq(UserWallet::getUserId, userId)
                .last("LIMIT 1"));
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setUserId(userId);
            wallet.setAmount(BigDecimal.ZERO);
            iUserWalletService.save(wallet);
        }
        iUserWalletService.decr(userId, amount);
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setAmount(amount);
        tx.setTransactionType(2);
        tx.setDirection(2);
        tx.setBizType(2);
        tx.setBizId(order.getId());
        tx.setStatus(2);
        tx.setTitle("订单支付");
        tx.setDescription("零钱支付订单 " + order.getOrderNo());
        iUserWalletTransactionService.save(tx);
        orderPayNotifyService.handlePaymentSuccess("wallet", order.getOrderNo(), "WALLET_" + System.currentTimeMillis());
    }

    @Override
    public void mockPay(Long userId, String orderId) {
        if (!StringUtils.contains(activeProfiles, "dev")) {
            throw new BizException("模拟支付仅开发环境可用");
        }
        if (StringUtils.isBlank(orderId)) {
            throw new BizException("订单号不能为空");
        }
        MallOrder order = getOwnedOrder(userId, orderId);
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            throw new BizException("订单状态不可支付");
        }
        String tradeNo = "MOCK_" + System.currentTimeMillis();
        orderPayNotifyService.handlePaymentSuccess("mock", order.getOrderNo(), tradeNo);
    }

    @Override
    public AppPageVo<OrderListVo> list(Long userId, Integer status, Integer page, Integer limit) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        Page<MallOrder> p = new Page<>(pageNum, size);
        QueryWrapper<MallOrder> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(MallOrder::getUserId, userId)
                .eq(status != null, MallOrder::getStatus, status)
                .orderByDesc(MallOrder::getCreateTime);
        IPage<MallOrder> entityPage = iMallOrderService.page(p, qw);
        List<OrderListVo> list = entityPage.getRecords().stream()
                .map(this::toListVo)
                .collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public OrderDetailVo detail(Long userId, String orderId) {
        MallOrder order = getOwnedOrder(userId, orderId);
        return toDetailVo(order);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirm(Long userId, String orderId) {
        MallOrder order = getOwnedOrder(userId, orderId);
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_RECEIVE.getCode())) {
            throw new BizException("订单状态不可确认收货");
        }
        MallOrder update = new MallOrder();
        update.setId(order.getId());
        update.setStatus(OrderStatus.COMPLETED.getCode());
        update.setConfirmTime(LocalDateTime.now());
        iMallOrderService.updateById(update);
        memberGrowthService.grantOnOrderConfirm(order);
        mallReferralCommissionService.settleOnOrderComplete(order);
        notificationTemplateService.sendOrderCompleted(userId, order.getOrderNo());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancel(Long userId, String orderId) {
        MallOrder order = getOwnedOrder(userId, orderId);
        Integer status = order.getStatus();
        if (Objects.equals(status, OrderStatus.PENDING_PAY.getCode())) {
            MallOrder update = new MallOrder();
            update.setId(order.getId());
            update.setStatus(OrderStatus.CANCELLED.getCode());
            iMallOrderService.updateById(update);
            if ("consultation".equals(order.getOrderType())) {
                consultationService.onOrderCancelled(order.getOrderNo());
            }
            return;
        }
        if ("canteen".equals(order.getOrderType())
                && (Objects.equals(status, OrderStatus.PENDING_USE.getCode())
                || Objects.equals(status, OrderStatus.PENDING_SHIP.getCode()))) {
            canteenService.assertCancellable(order.getOrderNo());
            tryRefundQuietly(order);
            canteenService.markCancelled(order.getOrderNo());
            MallOrder update = new MallOrder();
            update.setId(order.getId());
            update.setStatus(OrderStatus.CANCELLED.getCode());
            iMallOrderService.updateById(update);
            notificationTemplateService.sendCanteenCancelled(userId, order.getOrderNo());
            return;
        }
        throw new BizException("订单状态不可取消");
    }

    @Override
    public int cancelExpiredUnpaidOrders() {
        int minutes = resolveOrderTimeoutMinutes();
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(minutes);
        List<MallOrder> expired = iMallOrderService.list(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getStatus, OrderStatus.PENDING_PAY.getCode())
                .in(MallOrder::getOrderType, UNPAID_TIMEOUT_ORDER_TYPES)
                .lt(MallOrder::getCreateTime, deadline)
                .orderByAsc(MallOrder::getId)
                .last("LIMIT 200"));
        if (expired.isEmpty()) {
            return 0;
        }
        int cancelled = 0;
        for (MallOrder order : expired) {
            try {
                self.cancelOneExpiredUnpaid(order.getId());
                cancelled++;
            } catch (Exception e) {
                log.warn("超时取消未支付订单失败 orderNo={}, err={}", order.getOrderNo(), e.getMessage());
            }
        }
        return cancelled;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void cancelOneExpiredUnpaid(Long orderId) {
        if (orderId == null) {
            return;
        }
        MallOrder order = iMallOrderService.getById(orderId);
        if (order == null || !Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            return;
        }
        if (!UNPAID_TIMEOUT_ORDER_TYPES.contains(StringUtils.defaultString(order.getOrderType()))) {
            return;
        }
        int minutes = resolveOrderTimeoutMinutes();
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(minutes);
        if (order.getCreateTime() == null || !order.getCreateTime().isBefore(deadline)) {
            return;
        }
        boolean updated = iMallOrderService.update(new MallOrder(), new LambdaUpdateWrapper<MallOrder>()
                .eq(MallOrder::getId, order.getId())
                .eq(MallOrder::getStatus, OrderStatus.PENDING_PAY.getCode())
                .set(MallOrder::getStatus, OrderStatus.CANCELLED.getCode()));
        if (!updated) {
            return;
        }
        if ("canteen".equals(order.getOrderType())) {
            try {
                canteenService.markCancelled(order.getOrderNo());
            } catch (Exception e) {
                log.warn("食堂超时取消同步履约单失败 orderNo={}, err={}", order.getOrderNo(), e.getMessage());
            }
        }
        log.info("超时自动取消未支付订单 orderNo={}, type={}, timeoutMinutes={}",
                order.getOrderNo(), order.getOrderType(), minutes);
    }

    private int resolveOrderTimeoutMinutes() {
        String raw = ConfigUtil.getConfigValueOrDefault(CONFIG_ORDER_TIMEOUT);
        if (StringUtils.isBlank(raw)) {
            return DEFAULT_ORDER_TIMEOUT_MINUTES;
        }
        try {
            int minutes = Integer.parseInt(raw.trim());
            return minutes > 0 ? minutes : DEFAULT_ORDER_TIMEOUT_MINUTES;
        } catch (NumberFormatException e) {
            log.warn("配置 {} 非法: {}，使用默认 {} 分钟", CONFIG_ORDER_TIMEOUT, raw, DEFAULT_ORDER_TIMEOUT_MINUTES);
            return DEFAULT_ORDER_TIMEOUT_MINUTES;
        }
    }

    private void tryRefundQuietly(MallOrder order) {
        if (order.getPayAmount() == null || order.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        String channel = PayMethodUtils.resolveRefundChannel(order.getPayMethod());
        if (channel == null) {
            log.info("食堂取消跳过渠道退款（非微信/支付宝）orderNo={}, payMethod={}",
                    order.getOrderNo(), order.getPayMethod());
            return;
        }
        try {
            RefundRequest refundRequest = new RefundRequest();
            refundRequest.setChannel(channel);
            refundRequest.setOrderNo(order.getOrderNo());
            refundRequest.setAmount(order.getPayAmount());
            refundRequest.setRefundAmount(order.getPayAmount());
            refundRequest.setRefundNo("R" + GenUtil.genOrderNo());
            refundRequest.setReason("食堂订餐用户取消");
            iPayService.refund(refundRequest);
        } catch (Exception e) {
            log.warn("食堂订单退款调用失败（订单仍会取消）orderNo={}, channel={}, err={}",
                    order.getOrderNo(), channel, e.getMessage());
        }
    }

    @Override
    public LogisticsVo logistics(Long userId, String orderId) {
        MallOrder order = getOwnedOrder(userId, orderId);
        Logistics logistics = iLogisticsService.getOne(new QueryWrapper<Logistics>().lambda()
                .eq(Logistics::getOrderNo, order.getOrderNo())
                .last("LIMIT 1"));
        if (logistics == null) {
            LogisticsVo vo = new LogisticsVo();
            vo.setStatusName("暂无物流信息");
            vo.setLatestDesc("");
            vo.setTimeline(Collections.emptyList());
            return vo;
        }
        return toLogisticsVo(logistics);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void ship(OrderShipBo bo) {
        if (StringUtils.isBlank(bo.getOrderNo())) {
            throw new BizException("订单号不能为空");
        }
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, bo.getOrderNo())
                .last("LIMIT 1"));
        if (order == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_SHIP.getCode())) {
            throw new BizException("订单状态不可发货");
        }
        MallOrder update = new MallOrder();
        update.setId(order.getId());
        update.setStatus(OrderStatus.PENDING_RECEIVE.getCode());
        update.setShipTime(LocalDateTime.now());
        iMallOrderService.updateById(update);

        Logistics logistics = iLogisticsService.getOne(new QueryWrapper<Logistics>().lambda()
                .eq(Logistics::getOrderNo, order.getOrderNo())
                .last("LIMIT 1"));
        if (logistics == null) {
            logistics = new Logistics();
            logistics.setOrderId(order.getId());
            logistics.setOrderNo(order.getOrderNo());
        }
        logistics.setCompany(bo.getCompany());
        logistics.setTrackingNo(bo.getTrackingNo());
        logistics.setStatusName("运输中");
        logistics.setLatestDesc("您的包裹已发货");
        logistics.setLatestTime(LocalDateTime.now());
        List<Map<String, String>> timeline = new ArrayList<>();
        Map<String, String> node = new LinkedHashMap<>();
        node.put("desc", "您的包裹已发货，物流公司：" + bo.getCompany());
        node.put("time", LocalDateTime.now().toString().replace('T', ' '));
        timeline.add(node);
        logistics.setTimelineJson(JSON.toJSONString(timeline));
        if (logistics.getId() == null) {
            iLogisticsService.save(logistics);
        } else {
            iLogisticsService.updateById(logistics);
        }
        notificationTemplateService.sendOrderShipped(order.getUserId(), order.getOrderNo());
    }

    private void markPayMethod(Long orderId, String payMethod) {
        MallOrder update = new MallOrder();
        update.setId(orderId);
        update.setPayMethod(payMethod);
        iMallOrderService.updateById(update);
    }

    private UnifiedPayRequest buildPayRequest(MallOrder order, String openId, String channel,
                                              String tradeType, PayScene payScene, String returnUrl) {
        BusinessType businessType = BusinessType.fromCode(order.getBusinessType());
        String clientType = RequestUtil.getClientType();
        if (StringUtils.isBlank(clientType)) {
            clientType = ClientEnum.USER.getCode();
        }
        ClientEnum client = ClientEnum.fromCode(clientType);
        String domain = ConfigUtil.getConfigValue(client.getDomain());
        PayChannel payChannel = PayChannel.fromCode(channel);
        UnifiedPayRequest.UnifiedPayRequestBuilder builder = UnifiedPayRequest.builder()
                .orderNo(order.getOrderNo())
                .tradeType(tradeType)
                .amount(order.getPayAmount())
                .channel(channel)
                .returnUrl(StringUtils.defaultString(returnUrl))
                .clientIp("127.0.0.1")
                .openId(openId)
                .subject(businessType.getDesc())
                .notifyUrl(PayNotifyUrlUtil.build(domain, contextPath, payChannel.getValue()));
        if ("wx".equals(channel)) {
            // 按 payScene 选 AppId；tradeType 只表示微信统一下单类型
            PayScene scene = payScene != null ? payScene : PayScene.fromLegacyTradeType(tradeType);
            String appId = ConfigUtil.getConfigValue(PayConfigCache.wxAppIdByPayScene(scene).getCode());
            builder.appId(appId);
        }
        return builder.build();
    }

    /** 优先 payScene；无则兼容旧 tradeType；都空默认小程序 ma */
    private PayScene resolvePayScene(String payScene, String tradeType) {
        if (StringUtils.isNotBlank(payScene)) {
            return PayScene.fromCode(payScene);
        }
        return PayScene.fromLegacyTradeType(tradeType);
    }

    /**
     * ma → open_id（小程序），mp → mp_open_id（公众号）；h5/app 不传 openid。
     */
    private String resolveWxOpenId(PayScene scene, UserEntity user) {
        if (scene == PayScene.MA) {
            if (StringUtils.isBlank(user.getOpenId())) {
                throw new BizException("未绑定微信小程序，无法支付");
            }
            return user.getOpenId();
        }
        if (scene == PayScene.MP) {
            if (StringUtils.isBlank(user.getMpOpenId())) {
                throw new BizException("未绑定微信公众号，无法支付");
            }
            return user.getMpOpenId();
        }
        return null;
    }

    private List<LineItem> resolveLineItems(Long userId, CreateOrderBo bo) {
        List<LineItem> items = new ArrayList<>();
        if (bo.getCartIds() != null && !bo.getCartIds().isEmpty()) {
            List<Cart> carts = iCartService.list(new QueryWrapper<Cart>().lambda()
                    .eq(Cart::getUserId, userId)
                    .in(Cart::getId, bo.getCartIds()));
            for (Cart cart : carts) {
                items.add(fromCart(cart));
            }
        }
        if (bo.getItems() != null) {
            for (CreateOrderBo.OrderLineBo line : bo.getItems()) {
                items.add(fromOrderLine(line));
            }
        }
        return items;
    }

    private LineItem fromCart(Cart cart) {
        LineItem item = new LineItem();
        item.productId = cart.getProductId();
        item.productCode = cart.getProductCode();
        item.skuId = cart.getSkuId();
        item.skuCode = cart.getSkuCode();
        item.productName = cart.getProductName();
        item.productImage = cart.getProductImage();
        item.specLabel = cart.getSpecLabel();
        item.price = cart.getPrice();
        item.quantity = cart.getQuantity();
        return item;
    }

    private LineItem fromOrderLine(CreateOrderBo.OrderLineBo line) {
        Integer effectiveQty = line.effectiveQty();
        if (line.getProductId() == null || effectiveQty == null || effectiveQty < 1) {
            throw new BizException("商品参数不正确");
        }
        Product product = iProductService.getById(line.getProductId());
        if (product == null || !Objects.equals(product.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ProductSku sku = null;
        if (line.getSkuId() != null) {
            sku = iProductSkuService.getById(line.getSkuId());
            if (sku == null || !Objects.equals(sku.getProductId(), product.getId())) {
                throw new BizException("商品规格不存在");
            }
        }
        LineItem item = new LineItem();
        item.productId = product.getId();
        item.productCode = product.getProductCode();
        item.productName = product.getName();
        item.productImage = product.getCoverImage();
        item.quantity = effectiveQty;
        if (sku != null) {
            item.skuId = sku.getId();
            item.skuCode = sku.getSkuCode();
            item.specLabel = sku.getSpecLabel();
            item.price = sku.getPrice();
        } else {
            item.price = product.getPrice();
        }
        return item;
    }

    private UserAddress resolveAddress(Long userId, Long addressId) {
        if (addressId == null) {
            return null;
        }
        UserAddress address = iUserAddressService.getById(addressId);
        if (address == null || !userId.equals(address.getUserId())) {
            throw new BizException(AppError.ADDRESS_NOT_FOUND);
        }
        return address;
    }

    private UserCoupon resolveCoupon(Long userId, Long couponId, BigDecimal goodsAmount) {
        if (couponId == null) {
            return null;
        }
        UserCoupon coupon = iUserCouponService.getById(couponId);
        if (coupon == null || !userId.equals(coupon.getUserId())) {
            throw new BizException("优惠券不存在");
        }
        if (!Objects.equals(coupon.getStatus(), 1)) {
            throw new BizException("优惠券不可用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getValidStart()) || now.isAfter(coupon.getValidEnd())) {
            throw new BizException("优惠券已过期");
        }
        if (goodsAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BizException("未达到优惠券使用门槛");
        }
        return coupon;
    }

    private BigDecimal calcShipping(BigDecimal goodsAmount, String orderType) {
        if (!isPhysicalOrder(orderType)) {
            return BigDecimal.ZERO;
        }
        if (goodsAmount.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_FEE;
    }

    private boolean isPhysicalOrder(String orderType) {
        return "product".equals(orderType) || "mall".equals(orderType)
                || StringUtils.isBlank(orderType);
    }

    private String resolveBusinessType(String orderType) {
        if ("canteen".equals(orderType)) {
            return BusinessType.CANTEEN.getCode();
        }
        if ("service".equals(orderType)) {
            return BusinessType.SERVICE.getCode();
        }
        if ("consultation".equals(orderType)) {
            return BusinessType.CONSULTATION.getCode();
        }
        if ("groupbuy".equals(orderType)) {
            return BusinessType.GROUPBUY.getCode();
        }
        return BusinessType.MALL.getCode();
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

    private MallOrder getOwnedOrder(Long userId, String orderId) {
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, orderId)
                .last("LIMIT 1"));
        if (order == null || !userId.equals(order.getUserId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return order;
    }

    private OrderListVo toListVo(MallOrder order) {
        OrderListVo vo = new OrderListVo();
        vo.setOrderId(order.getOrderNo());
        vo.setOrderType(order.getOrderType());
        vo.setStatus(order.getStatus());
        vo.setStatusName(OrderStatus.descOf(order.getStatus()));
        vo.setCanCancel(resolveCanCancel(order));
        vo.setReviewed(resolveReviewed(order));
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setRewardPoints(calcOrderRewardPoints(order.getPayAmount()));
        vo.setCreateTime(order.getCreateTime());
        List<OrderItem> items = iOrderItemService.list(new QueryWrapper<OrderItem>().lambda()
                .eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(item -> {
            OrderListVo.OrderItemBriefVo brief = new OrderListVo.OrderItemBriefVo();
            brief.setProductName(item.getProductName());
            brief.setProductImage(item.getProductImage());
            brief.setSpecLabel(item.getSpecLabel());
            brief.setQuantity(item.getQuantity());
            brief.setPrice(item.getPrice());
            return brief;
        }).collect(Collectors.toList()));
        return vo;
    }

    private OrderDetailVo toDetailVo(MallOrder order) {
        OrderDetailVo vo = new OrderDetailVo();
        vo.setOrderId(order.getOrderNo());
        vo.setOrderType(order.getOrderType());
        vo.setStatus(order.getStatus());
        vo.setStatusName(OrderStatus.descOf(order.getStatus()));
        vo.setCanCancel(resolveCanCancel(order));
        vo.setReviewed(resolveReviewed(order));
        vo.setGoodsAmount(order.getGoodsAmount());
        vo.setShippingAmount(order.getShippingAmount());
        vo.setCouponAmount(order.getCouponAmount());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPayAmount(order.getPayAmount());
        vo.setRewardPoints(calcOrderRewardPoints(order.getPayAmount()));
        vo.setCouponName(order.getCouponName());
        vo.setReceiverName(order.getReceiverName());
        vo.setReceiverPhone(order.getReceiverPhone());
        vo.setReceiverAddress(order.getReceiverAddress());
        vo.setRemark(order.getRemark());
        vo.setPayMethod(order.getPayMethod());
        vo.setPayTime(order.getPayTime());
        vo.setShipTime(order.getShipTime());
        vo.setConfirmTime(order.getConfirmTime());
        vo.setCreateTime(order.getCreateTime());
        List<OrderItem> items = iOrderItemService.list(new QueryWrapper<OrderItem>().lambda()
                .eq(OrderItem::getOrderId, order.getId()));
        vo.setItems(items.stream().map(item -> {
            OrderDetailVo.OrderItemVo itemVo = new OrderDetailVo.OrderItemVo();
            BeanUtils.copyProperties(item, itemVo);
            return itemVo;
        }).collect(Collectors.toList()));
        if ("canteen".equals(order.getOrderType())) {
            vo.setVoucher(canteenService.buildVoucher(order.getOrderNo()));
            vo.setCanteenFulfillType(canteenService.resolveFulfillType(order.getOrderNo()));
        }
        return vo;
    }

    /** 与 MemberGrowthServiceImpl 确认收货赠分规则一致：实付 × biz_order_points_rate（默认 1） */
    private int calcOrderRewardPoints(BigDecimal payAmount) {
        if (payAmount == null || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        int rate = 1;
        String config = ConfigUtil.getConfigValueOrDefault("biz_order_points_rate");
        if (StringUtils.isNotBlank(config)) {
            try {
                rate = Integer.parseInt(config.trim());
            } catch (Exception ignored) {
                rate = 1;
            }
        }
        return payAmount.multiply(BigDecimal.valueOf(rate)).intValue();
    }

    private boolean resolveCanCancel(MallOrder order) {
        if (Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            return true;
        }
        if ("canteen".equals(order.getOrderType())
                && (Objects.equals(order.getStatus(), OrderStatus.PENDING_USE.getCode())
                || Objects.equals(order.getStatus(), OrderStatus.PENDING_SHIP.getCode()))) {
            return canteenService.canCancel(order.getOrderNo());
        }
        return false;
    }

    private boolean resolveReviewed(MallOrder order) {
        if (!"service".equals(order.getOrderType())) {
            return false;
        }
        return serviceBookingBizService.hasReviewed(order.getOrderNo());
    }

    private CreateOrderResultVo createCanteenViaBo(Long userId, CreateOrderBo bo) {
        CanteenOrderBo canteenBo = new CanteenOrderBo();
        canteenBo.setMealDate(StringUtils.defaultIfBlank(bo.getMealDate(),
                java.time.LocalDate.now().toString()));
        canteenBo.setMealType(StringUtils.defaultIfBlank(bo.getMealType(), "lunch"));
        canteenBo.setFulfillType(bo.getFulfillType());
        canteenBo.setAddressId(bo.getAddressId());
        canteenBo.setRemark(bo.getRemark());
        if (bo.getDishItems() != null && !bo.getDishItems().isEmpty()) {
            canteenBo.setItems(bo.getDishItems().stream().map(line -> {
                CanteenOrderBo.DishLineBo dishLine = new CanteenOrderBo.DishLineBo();
                dishLine.setDishId(line.getDishId());
                dishLine.setQuantity(line.effectiveQty());
                return dishLine;
            }).collect(Collectors.toList()));
        } else if (bo.getItems() != null) {
            canteenBo.setItems(bo.getItems().stream().map(line -> {
                CanteenOrderBo.DishLineBo dishLine = new CanteenOrderBo.DishLineBo();
                dishLine.setDishId(line.getProductId());
                dishLine.setQuantity(line.effectiveQty());
                return dishLine;
            }).collect(Collectors.toList()));
        }
        return canteenService.createOrder(userId, canteenBo);
    }

    private CreateOrderResultVo createServiceViaBo(Long userId, CreateOrderBo bo) {
        if (bo.getServiceId() == null || bo.getSlotId() == null) {
            throw new BizException("服务预约参数不完整");
        }
        ServiceBookBo bookBo = new ServiceBookBo();
        bookBo.setServiceId(bo.getServiceId());
        bookBo.setSlotId(bo.getSlotId());
        bookBo.setBookDate(StringUtils.defaultIfBlank(bo.getBookDate(),
                java.time.LocalDate.now().toString()));
        bookBo.setAddressId(bo.getAddressId());
        bookBo.setRemark(bo.getRemark());
        return serviceBookingBizService.book(userId, bookBo);
    }

    private LogisticsVo toLogisticsVo(Logistics logistics) {
        LogisticsVo vo = new LogisticsVo();
        vo.setStatusName(logistics.getStatusName());
        vo.setLatestDesc(logistics.getLatestDesc());
        vo.setCompany(logistics.getCompany());
        vo.setTrackingNo(logistics.getTrackingNo());
        if (StringUtils.isBlank(logistics.getTimelineJson())) {
            vo.setTimeline(Collections.emptyList());
            return vo;
        }
        List<Map<String, String>> raw = JSON.parseObject(logistics.getTimelineJson(),
                new TypeReference<List<Map<String, String>>>() {
                });
        vo.setTimeline(raw.stream().map(node -> {
            LogisticsVo.TimelineItemVo item = new LogisticsVo.TimelineItemVo();
            item.setDesc(node.get("desc"));
            String timeStr = node.get("time");
            if (StringUtils.isNotBlank(timeStr)) {
                item.setTime(LocalDateTime.parse(timeStr.replace(' ', 'T')));
            }
            return item;
        }).collect(Collectors.toList()));
        return vo;
    }

    private static class LineItem {
        private Long productId;
        private String productCode;
        private Long skuId;
        private String skuCode;
        private String productName;
        private String productImage;
        private String specLabel;
        private BigDecimal price;
        private Integer quantity;
    }
}
