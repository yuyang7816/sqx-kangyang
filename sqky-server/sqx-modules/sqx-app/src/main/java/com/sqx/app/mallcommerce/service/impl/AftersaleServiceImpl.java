package com.sqx.app.mallcommerce.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.mallcommerce.db.service.IAftersaleOrderService;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.domain.bo.AftersaleAuditBo;
import com.sqx.app.mallcommerce.domain.bo.AftersaleConfirmRefundBo;
import com.sqx.app.mallcommerce.domain.bo.AftersaleSubmitBo;
import com.sqx.app.mallcommerce.domain.entity.AftersaleOrder;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.domain.vo.AftersaleVo;
import com.sqx.app.mallcommerce.enums.AftersaleStatus;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.mallcommerce.service.AftersaleService;
import com.sqx.app.marketing.points.db.service.IPointsLogService;
import com.sqx.app.marketing.points.domain.entity.PointsLog;
import com.sqx.app.marketing.points.service.PointsAccountService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.pay.utils.PayMethodUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class AftersaleServiceImpl implements AftersaleService {

    @Resource
    private IAftersaleOrderService iAftersaleOrderService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IPayService iPayService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private PointsAccountService pointsAccountService;
    @Resource
    private IPointsLogService iPointsLogService;

    @Override
    public List<Map<String, String>> reasons() {
        List<Map<String, String>> list = new ArrayList<>();
        list.add(reason("quality", "商品质量问题"));
        list.add(reason("wrong_item", "发错货/漏发"));
        list.add(reason("not_match", "与描述不符"));
        list.add(reason("no_need", "不想要了"));
        list.add(reason("other", "其他原因"));
        return list;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public AftersaleVo submit(Long userId, AftersaleSubmitBo bo) {
        if (StringUtils.isBlank(bo.getOrderId())) {
            throw new BizException("订单号不能为空");
        }
        MallOrder order = findOrderByNo(bo.getOrderId());
        if (order == null || !userId.equals(order.getUserId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (order.getStatus() < OrderStatus.PENDING_SHIP.getCode()) {
            throw new BizException("当前订单不可申请售后");
        }
        long exists = iAftersaleOrderService.count(new QueryWrapper<AftersaleOrder>().lambda()
                .eq(AftersaleOrder::getOrderNo, order.getOrderNo())
                .in(AftersaleOrder::getStatus,
                        AftersaleStatus.APPLYING.getCode(),
                        AftersaleStatus.APPROVED.getCode(),
                        AftersaleStatus.RETURNING.getCode()));
        if (exists > 0) {
            throw new BizException("该订单已有进行中的售后");
        }
        AftersaleOrder entity = new AftersaleOrder();
        entity.setAftersaleNo(GenUtil.genOrderNo());
        entity.setOrderId(order.getId());
        entity.setOrderNo(order.getOrderNo());
        entity.setUserId(userId);
        entity.setAftersaleType(StringUtils.defaultIfBlank(bo.getAftersaleType(), "refund_return"));
        entity.setReason(bo.getReason());
        entity.setDescription(bo.getDescription());
        if (bo.getImages() != null && !bo.getImages().isEmpty()) {
            entity.setImages(JSON.toJSONString(bo.getImages()));
        }
        entity.setStatus(AftersaleStatus.APPLYING.getCode());
        iAftersaleOrderService.save(entity);
        return toVo(entity, order);
    }

    @Override
    public AftersaleVo detail(Long userId, Long id) {
        AftersaleOrder entity = iAftersaleOrderService.getById(id);
        if (entity == null || !userId.equals(entity.getUserId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        MallOrder order = findOrderByNo(entity.getOrderNo());
        return toVo(entity, order);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void fillReturn(Long userId, Long id, String trackNo, String expressCompany) {
        AftersaleOrder entity = iAftersaleOrderService.getById(id);
        if (entity == null || !userId.equals(entity.getUserId())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!AftersaleStatus.APPROVED.getCode().equals(entity.getStatus())
                && !AftersaleStatus.RETURNING.getCode().equals(entity.getStatus())) {
            throw new BizException("当前状态不可填写退货物流");
        }
        if (StringUtils.isBlank(trackNo)) {
            throw new BizException("物流单号不能为空");
        }
        AftersaleOrder update = new AftersaleOrder();
        update.setId(entity.getId());
        update.setReturnTrackingNo(trackNo.trim());
        if (StringUtils.isNotBlank(expressCompany)) {
            update.setReturnExpressCompany(expressCompany.trim());
        }
        update.setStatus(AftersaleStatus.RETURNING.getCode());
        iAftersaleOrderService.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void audit(AftersaleAuditBo bo) {
        AftersaleOrder entity = iAftersaleOrderService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!AftersaleStatus.APPLYING.getCode().equals(entity.getStatus())) {
            throw new BizException("售后单非待审核状态");
        }
        MallOrder order = findOrderByNo(entity.getOrderNo());
        if (order == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        AftersaleOrder update = new AftersaleOrder();
        update.setId(entity.getId());
        update.setAuditRemark(bo.getAuditRemark());
        update.setAuditTime(LocalDateTime.now());
        if (Boolean.TRUE.equals(bo.getApproved())) {
            if ("refund_only".equals(entity.getAftersaleType())) {
                executeRefund(entity, order, bo.getAuditRemark());
                return;
            }
            update.setStatus(AftersaleStatus.APPROVED.getCode());
            iAftersaleOrderService.updateById(update);
            notificationTemplateService.sendAftersaleAuditResult(
                    entity.getUserId(), entity.getId(), entity.getAftersaleNo(),
                    entity.getOrderNo(), true, bo.getAuditRemark());
        } else {
            update.setStatus(AftersaleStatus.REJECTED.getCode());
            iAftersaleOrderService.updateById(update);
            notificationTemplateService.sendAftersaleAuditResult(
                    entity.getUserId(), entity.getId(), entity.getAftersaleNo(),
                    entity.getOrderNo(), false, bo.getAuditRemark());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirmRefund(AftersaleConfirmRefundBo bo) {
        if (bo.getId() == null) {
            throw new BizException("售后ID不能为空");
        }
        AftersaleOrder entity = iAftersaleOrderService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!AftersaleStatus.RETURNING.getCode().equals(entity.getStatus())) {
            throw new BizException("仅「退货中」状态可确认退款");
        }
        MallOrder order = findOrderByNo(entity.getOrderNo());
        if (order == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        executeRefund(entity, order, bo.getRemark());
    }

    private void executeRefund(AftersaleOrder entity, MallOrder order, String remark) {
        BigDecimal refundAmount = order.getPayAmount();
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("订单无可退金额");
        }
        invokeRefund(order, refundAmount, entity.getReason());
        clawbackOrderPoints(order);

        AftersaleOrder aftersaleUpdate = new AftersaleOrder();
        aftersaleUpdate.setId(entity.getId());
        aftersaleUpdate.setStatus(AftersaleStatus.REFUNDED.getCode());
        aftersaleUpdate.setAuditTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(remark)) {
            aftersaleUpdate.setAuditRemark(remark);
        }
        iAftersaleOrderService.updateById(aftersaleUpdate);

        MallOrder orderUpdate = new MallOrder();
        orderUpdate.setId(order.getId());
        orderUpdate.setStatus(OrderStatus.CANCELLED.getCode());
        iMallOrderService.updateById(orderUpdate);

        String amountText = refundAmount.stripTrailingZeros().toPlainString();
        notificationTemplateService.sendAftersaleRefunded(
                entity.getUserId(), entity.getId(), entity.getAftersaleNo(),
                entity.getOrderNo(), amountText);
    }

    /** 微信/支付宝原路退；零钱/mock 退回钱包 */
    private void invokeRefund(MallOrder order, BigDecimal refundAmount, String reason) {
        String channel = PayMethodUtils.resolveRefundChannel(order.getPayMethod());
        if (channel != null) {
            try {
                RefundRequest refundRequest = new RefundRequest();
                refundRequest.setChannel(channel);
                refundRequest.setOrderNo(order.getOrderNo());
                refundRequest.setAmount(order.getPayAmount());
                refundRequest.setRefundAmount(refundAmount);
                refundRequest.setRefundNo("R" + GenUtil.genOrderNo());
                refundRequest.setReason(StringUtils.defaultIfBlank(reason, "售后退款"));
                iPayService.refund(refundRequest);
            } catch (Exception e) {
                log.error("售后退款失败 orderNo={}, channel={}, err={}", order.getOrderNo(), channel, e.getMessage(), e);
                throw new BizException("退款失败：" + e.getMessage());
            }
            return;
        }
        String method = order.getPayMethod() == null ? "" : order.getPayMethod().trim().toLowerCase();
        if ("wallet".equals(method) || "mock".equals(method) || StringUtils.isBlank(method)) {
            creditWalletRefund(order.getUserId(), order, refundAmount);
            return;
        }
        throw new BizException("该订单支付方式不支持退款：" + order.getPayMethod());
    }

    private void creditWalletRefund(Long userId, MallOrder order, BigDecimal amount) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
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
        iUserWalletService.incr(userId, amount);
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setAmount(amount);
        tx.setTransactionType(3);
        tx.setDirection(1);
        tx.setBizType(5);
        tx.setBizId(order.getId());
        tx.setStatus(2);
        tx.setTitle("订单退款");
        tx.setDescription("售后退款入账 " + order.getOrderNo());
        iUserWalletTransactionService.save(tx);
    }

    /** 若确认收货已赠积分，退款时幂等扣回 */
    private void clawbackOrderPoints(MallOrder order) {
        if (order == null || order.getUserId() == null || StringUtils.isBlank(order.getOrderNo())) {
            return;
        }
        PointsLog earn = iPointsLogService.getOne(new QueryWrapper<PointsLog>().lambda()
                .eq(PointsLog::getUserId, order.getUserId())
                .eq(PointsLog::getSourceType, PointsAccountService.SOURCE_ORDER_CONFIRM)
                .eq(PointsLog::getSourceId, order.getOrderNo())
                .last("LIMIT 1"));
        if (earn == null || earn.getChangePoints() == null || earn.getChangePoints() <= 0) {
            return;
        }
        try {
            pointsAccountService.changePoints(
                    order.getUserId(),
                    -earn.getChangePoints(),
                    PointsAccountService.SOURCE_ORDER_REFUND,
                    order.getOrderNo(),
                    "售后退款扣回积分",
                    "订单 " + order.getOrderNo() + " 退款扣回积分 -" + earn.getChangePoints());
        } catch (Exception e) {
            log.warn("售后退款扣回积分失败 orderNo={}, err={}", order.getOrderNo(), e.getMessage());
        }
    }

    private MallOrder findOrderByNo(String orderNo) {
        return iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
    }

    private Map<String, String> reason(String code, String name) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("code", code);
        map.put("name", name);
        return map;
    }

    private AftersaleVo toVo(AftersaleOrder entity, MallOrder order) {
        AftersaleVo vo = new AftersaleVo();
        vo.setId(entity.getId());
        vo.setAftersaleNo(entity.getAftersaleNo());
        vo.setOrderId(entity.getOrderNo());
        vo.setAftersaleType(entity.getAftersaleType());
        vo.setReason(entity.getReason());
        vo.setDescription(entity.getDescription());
        if (StringUtils.isNotBlank(entity.getImages())) {
            vo.setImages(JSON.parseArray(entity.getImages(), String.class));
        } else {
            vo.setImages(Collections.emptyList());
        }
        vo.setStatus(entity.getStatus());
        vo.setStatusName(AftersaleStatus.descOf(entity.getStatus()));
        vo.setReturnTrackingNo(entity.getReturnTrackingNo());
        vo.setReturnExpressCompany(entity.getReturnExpressCompany());
        vo.setAuditRemark(entity.getAuditRemark());
        vo.setAuditTime(entity.getAuditTime());
        vo.setCreateTime(entity.getCreateTime());
        if (order != null && order.getPayAmount() != null) {
            vo.setRefundAmount(order.getPayAmount());
        }
        return vo;
    }
}
