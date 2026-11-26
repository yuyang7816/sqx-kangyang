package com.sqx.app.mallcommerce.pay;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.app.mallcommerce.db.service.*;
import com.sqx.app.mallcommerce.domain.entity.*;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.servicefulfillment.canteen.service.CanteenService;
import com.sqx.app.servicefulfillment.service.service.ServiceBookingBizService;
import com.sqx.app.marketing.groupbuy.service.GroupBuyService;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.wallet.wallet.service.UserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.utils.PayMethodUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 商城订单支付回调业务
 */
@Slf4j
@Service
public class OrderPayNotifyService {

    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private IProductService iProductService;
    @Resource
    private IProductSkuService iProductSkuService;
    @Resource
    private IUserCouponService iUserCouponService;
    @Resource
    private ICouponService iCouponService;
    @Resource
    private IUserService iUserService;
    @Resource
    private CanteenService canteenService;
    @Resource
    private ServiceBookingBizService serviceBookingBizService;
    @Resource
    private ConsultationService consultationService;
    @Resource
    private GroupBuyService groupBuyService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private UserWalletService userWalletService;

    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentSuccess(String channel, String outTradeNo, String tradeNo) {
        log.info("商城支付成功回调, channel={}, outTradeNo={}, tradeNo={}", channel, outTradeNo, tradeNo);
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, outTradeNo)
                .last("LIMIT 1"));
        if (order == null) {
            log.warn("商城订单不存在: {}", outTradeNo);
            return;
        }
        if (order.getStatus() != null && order.getStatus() >= OrderStatus.PENDING_SHIP.getCode()) {
            log.info("商城订单已处理，跳过: {}", outTradeNo);
            return;
        }

        if (isVipOrder(order)) {
            handleVipPaid(order, tradeNo, channel);
            return;
        }
        if (isWalletRechargeOrder(order)) {
            handleWalletRechargePaid(order, tradeNo, channel);
            return;
        }

        MallOrder update = new MallOrder();
        update.setId(order.getId());
        if (isFulfillmentOrder(order.getOrderType())) {
            update.setStatus(OrderStatus.PENDING_USE.getCode());
        } else {
            update.setStatus(OrderStatus.PENDING_SHIP.getCode());
        }
        update.setPayTime(LocalDateTime.now());
        update.setPayTradeNo(tradeNo);
        update.setPayMethod(PayMethodUtils.normalizeStoredPayMethod(
                StringUtils.defaultIfBlank(channel, "wxpay")));
        iMallOrderService.updateById(update);

        if (isFulfillmentOrder(order.getOrderType())) {
            handleFulfillmentPaid(order);
        } else {
            deductStock(order.getId());
        }
        markCouponUsed(order);
        if ("groupbuy".equals(order.getOrderType())) {
            groupBuyService.onPaymentSuccess(order.getOrderNo());
        }
        if ("seckill".equals(order.getOrderType())) {
            groupBuyService.onSeckillPaymentSuccess(order.getOrderNo());
        }
        notifyOrderPaidIfNeeded(order);
    }

    private void notifyOrderPaidIfNeeded(MallOrder order) {
        if (order.getUserId() == null || isVipOrder(order) || isFulfillmentOrder(order.getOrderType())) {
            return;
        }
        String amount = order.getPayAmount() == null ? null : order.getPayAmount().toPlainString();
        notificationTemplateService.sendOrderPaid(order.getUserId(), order.getOrderNo(), amount);
    }

    /**
     * 支付失败/关闭回调：仅记日志，不取消待付款订单。
     * 用户未付款可在订单列表再次支付；取消由用户主动取消或超时任务处理。
     */
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentFailed(String channel, String outTradeNo, String tradeNo) {
        log.info("支付失败/关闭回调（订单保持待付款可重试）, channel={}, outTradeNo={}, tradeNo={}",
                channel, outTradeNo, tradeNo);
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, outTradeNo)
                .last("LIMIT 1"));
        if (order == null) {
            log.warn("支付失败回调订单不存在: {}", outTradeNo);
            return;
        }
        if (!Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
            log.info("订单非待付款状态，跳过失败处理: {}", outTradeNo);
        }
    }

    private boolean isVipOrder(MallOrder order) {
        return BusinessType.VIP.getCode().equals(order.getBusinessType())
                || BusinessType.VIP.getCode().equals(order.getOrderType());
    }

    private boolean isWalletRechargeOrder(MallOrder order) {
        return BusinessType.WALLET.getCode().equals(order.getBusinessType())
                || BusinessType.WALLET.getCode().equals(order.getOrderType());
    }

    private void handleWalletRechargePaid(MallOrder order, String tradeNo, String channel) {
        MallOrder update = new MallOrder();
        update.setId(order.getId());
        update.setStatus(OrderStatus.COMPLETED.getCode());
        update.setPayTime(LocalDateTime.now());
        update.setConfirmTime(LocalDateTime.now());
        update.setPayTradeNo(tradeNo);
        update.setPayMethod(PayMethodUtils.normalizeStoredPayMethod(
                StringUtils.defaultIfBlank(channel, "wxpay")));
        iMallOrderService.updateById(update);

        userWalletService.creditOnRechargePaid(
                order.getUserId(),
                order.getOrderNo(),
                order.getPayAmount(),
                channel);
        log.info("零钱充值成功 orderNo={}, userId={}, amount={}",
                order.getOrderNo(), order.getUserId(), order.getPayAmount());
    }

    private void handleVipPaid(MallOrder order, String tradeNo, String channel) {
        MallOrder update = new MallOrder();
        update.setId(order.getId());
        update.setStatus(OrderStatus.COMPLETED.getCode());
        update.setPayTime(LocalDateTime.now());
        update.setPayTradeNo(tradeNo);
        update.setPayMethod(PayMethodUtils.normalizeStoredPayMethod(
                StringUtils.defaultIfBlank(channel, "wxpay")));
        iMallOrderService.updateById(update);

        if (order.getUserId() == null) {
            return;
        }
        UserEntity userUpdate = new UserEntity();
        userUpdate.setUserId(order.getUserId());
        userUpdate.setIsVip(1);
        userUpdate.setUserType(2);
        iUserService.updateById(userUpdate);
        log.info("VIP 支付成功，用户 {} 已开通会员", order.getUserId());
    }

    private boolean isFulfillmentOrder(String orderType) {
        return "canteen".equals(orderType) || "service".equals(orderType) || "consultation".equals(orderType);
    }

    private void handleFulfillmentPaid(MallOrder order) {
        if ("canteen".equals(order.getOrderType())) {
            canteenService.onPaymentSuccess(order.getOrderNo());
        } else if ("service".equals(order.getOrderType())) {
            serviceBookingBizService.onPaymentSuccess(order.getOrderNo());
        } else if ("consultation".equals(order.getOrderType())) {
            consultationService.onPaymentSuccess(order.getOrderNo());
        }
    }

    private void deductStock(Long orderId) {
        List<OrderItem> items = iOrderItemService.list(new QueryWrapper<OrderItem>().lambda()
                .eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            if (item.getSkuId() != null) {
                ProductSku sku = iProductSkuService.getById(item.getSkuId());
                if (sku != null) {
                    int stock = sku.getStock() == null ? 0 : sku.getStock();
                    if (stock < item.getQuantity()) {
                        throw new BizException("SKU库存不足");
                    }
                    ProductSku skuUpdate = new ProductSku();
                    skuUpdate.setId(sku.getId());
                    skuUpdate.setStock(stock - item.getQuantity());
                    iProductSkuService.updateById(skuUpdate);
                }
            }
            Product product = iProductService.getById(item.getProductId());
            if (product != null) {
                int stock = product.getStock() == null ? 0 : product.getStock();
                int sold = product.getSold() == null ? 0 : product.getSold();
                Product productUpdate = new Product();
                productUpdate.setId(product.getId());
                productUpdate.setStock(Math.max(stock - item.getQuantity(), 0));
                productUpdate.setSold(sold + item.getQuantity());
                iProductService.updateById(productUpdate);
            }
        }
    }

    private void markCouponUsed(MallOrder order) {
        if (order.getUserCouponId() == null) {
            return;
        }
        UserCoupon userCoupon = iUserCouponService.getById(order.getUserCouponId());
        if (userCoupon == null || Objects.equals(userCoupon.getStatus(), 2)) {
            return;
        }
        UserCoupon couponUpdate = new UserCoupon();
        couponUpdate.setId(userCoupon.getId());
        couponUpdate.setStatus(2);
        couponUpdate.setUsedOrderNo(order.getOrderNo());
        iUserCouponService.updateById(couponUpdate);

        Coupon coupon = iCouponService.getById(userCoupon.getCouponId());
        if (coupon != null) {
            Coupon templateUpdate = new Coupon();
            templateUpdate.setId(coupon.getId());
            templateUpdate.setUsedCount((coupon.getUsedCount() == null ? 0 : coupon.getUsedCount()) + 1);
            iCouponService.updateById(templateUpdate);
        }
    }
}
