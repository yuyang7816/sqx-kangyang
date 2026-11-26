package com.sqx.app.marketing.groupbuy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.address.db.service.IUserAddressService;
import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.db.service.IOrderItemService;
import com.sqx.app.mallcommerce.db.service.IProductService;
import com.sqx.app.mallcommerce.domain.bo.CreateOrderBo;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.domain.entity.OrderItem;
import com.sqx.app.mallcommerce.domain.entity.Product;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.marketing.groupbuy.db.service.IGroupBuyService;
import com.sqx.app.marketing.groupbuy.db.service.IGroupMemberService;
import com.sqx.app.marketing.groupbuy.domain.bo.*;
import com.sqx.app.marketing.groupbuy.domain.entity.GroupBuy;
import com.sqx.app.marketing.groupbuy.domain.entity.GroupMember;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyDetailVo;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyListVo;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupMemberVo;
import com.sqx.app.marketing.groupbuy.service.GroupBuyService;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.pay.utils.PayMethodUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class GroupBuyServiceImpl implements GroupBuyService {

    private static final long PAGE_SIZE = 10L;
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("8.00");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99.00");
    /** 开团后成团时限（小时），对齐需求 24h */
    private static final long GROUP_TTL_HOURS = 24L;
    private static final int MEMBER_PENDING = 0;
    private static final int MEMBER_PAID = 1;
    private static final int MEMBER_SUCCESS = 2;
    private static final int MEMBER_FAILED = 3;

    @Resource
    private IGroupBuyService iGroupBuyService;
    @Resource
    private IGroupMemberService iGroupMemberService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private IProductService iProductService;
    @Resource
    private IUserAddressService iUserAddressService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPayService iPayService;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Lazy
    @Resource
    private GroupBuyService self;

    @Override
    public AppPageVo<GroupBuyListVo> appList(Integer page, Integer limit, Long userId) {
        long current = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? PAGE_SIZE : limit.longValue();
        Page<GroupBuy> pg = new Page<>(current, size);
        QueryWrapper<GroupBuy> qw = new QueryWrapper<>();
        qw.lambda().eq(GroupBuy::getStatus, 1)
                .orderByAsc(GroupBuy::getSort)
                .orderByDesc(GroupBuy::getId);
        IPage<GroupBuy> result = iGroupBuyService.page(pg, qw);
        List<GroupBuyListVo> list = result.getRecords().stream().map(this::toListVo).collect(Collectors.toList());
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    @Override
    public GroupBuyDetailVo appDetail(Long id, Long userId) {
        GroupBuy entity = getActiveGroupBuy(id);
        GroupBuyDetailVo vo = toDetailVo(entity);
        List<GroupMember> members = iGroupMemberService.list(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, id)
                .in(GroupMember::getStatus, 1, 2)
                .orderByAsc(GroupMember::getJoinTime));
        vo.setMembers(members.stream().map(this::toMemberVo).collect(Collectors.toList()));
        if (userId != null) {
            long joined = iGroupMemberService.count(new QueryWrapper<GroupMember>().lambda()
                    .eq(GroupMember::getGroupBuyId, id)
                    .eq(GroupMember::getUserId, userId)
                    .in(GroupMember::getStatus, 0, 1, 2));
            vo.setHasJoined(joined > 0);
        } else {
            vo.setHasJoined(false);
        }
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResultVo join(Long userId, GroupJoinBo bo) {
        if (bo.getGroupId() == null) {
            throw new BizException("拼团活动不能为空");
        }
        CreateOrderBo orderBo = new CreateOrderBo();
        orderBo.setType("groupbuy");
        orderBo.setGroupId(bo.getGroupId());
        orderBo.setAddressId(bo.getAddressId());
        orderBo.setQuantity(bo.getQuantity() == null ? 1 : bo.getQuantity());
        return createOrderFromBo(userId, orderBo);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResultVo createOrderFromBo(Long userId, CreateOrderBo bo) {
        if (bo.getGroupId() == null) {
            throw new BizException("拼团活动不能为空");
        }
        GroupBuy activity = getActiveGroupBuy(bo.getGroupId());
        if (!"group".equals(activity.getType())) {
            throw new BizException("该活动不支持拼团下单");
        }
        UserAddress address = resolveAddress(userId, bo.getAddressId());
        int qty = resolveQty(bo);
        BigDecimal unitPrice = activity.getGroupPrice();
        if (unitPrice == null) {
            throw new BizException("拼团价格未配置");
        }
        BigDecimal goodsAmount = unitPrice.multiply(BigDecimal.valueOf(qty));
        BigDecimal shippingAmount = goodsAmount.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : SHIPPING_FEE;
        BigDecimal totalAmount = goodsAmount.add(shippingAmount);

        String orderNo = GenUtil.genOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType("groupbuy");
        order.setGroupBuyId(activity.getId());
        order.setBusinessType(BusinessType.GROUPBUY.getCode());
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(goodsAmount);
        order.setShippingAmount(shippingAmount);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setRemark(bo.getRemark());
        order.setPayMethod("wxpay");
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(buildAddressText(address));
        }
        iMallOrderService.save(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setOrderNo(orderNo);
        item.setProductId(activity.getProductId());
        item.setProductCode(activity.getProductCode());
        item.setProductName(StringUtils.defaultIfBlank(activity.getProductName(), activity.getName()));
        item.setProductImage(activity.getImage());
        item.setPrice(unitPrice);
        item.setQuantity(qty);
        item.setSubtotal(goodsAmount);
        iOrderItemService.save(item);

        UserEntity user = iUserService.getById(userId);
        GroupMember member = new GroupMember();
        member.setGroupBuyId(activity.getId());
        member.setActivityCode(activity.getActivityCode());
        member.setUserId(userId);
        if (user != null) {
            member.setUserName(user.getUserName());
            member.setAvatar(user.getAvatar());
        }
        member.setOrderNo(orderNo);
        member.setMallOrderId(order.getId());
        long paidCount = iGroupMemberService.count(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, activity.getId())
                .in(GroupMember::getStatus, 1, 2));
        member.setIsLeader(paidCount == 0 ? 1 : 0);
        member.setStatus(0);
        iGroupMemberService.save(member);

        return buildResult(order);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResultVo createSeckillOrderFromBo(Long userId, CreateOrderBo bo) {
        if (bo.getGroupId() == null) {
            throw new BizException("秒杀活动不能为空");
        }
        GroupBuy activity = getActiveSeckill(bo.getGroupId());
        int qty = resolveQty(bo);
        if (qty != 1) {
            throw new BizException("秒杀每次限购 1 件");
        }
        int sold = activity.getSeckillSold() == null ? 0 : activity.getSeckillSold();
        Integer total = activity.getSeckillTotal();
        if (total == null || total <= 0) {
            throw new BizException("秒杀库存未配置");
        }
        if (sold >= total) {
            throw new BizException("已抢光");
        }
        // 待付款占用：防止超卖
        long pendingHold = iMallOrderService.count(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getGroupBuyId, activity.getId())
                .eq(MallOrder::getOrderType, "seckill")
                .eq(MallOrder::getStatus, OrderStatus.PENDING_PAY.getCode()));
        if (sold + pendingHold >= total) {
            throw new BizException("已抢光，请稍后再试");
        }
        BigDecimal unitPrice = activity.getSeckillPrice();
        if (unitPrice == null) {
            throw new BizException("秒杀价格未配置");
        }
        UserAddress address = resolveAddress(userId, bo.getAddressId());
        BigDecimal goodsAmount = unitPrice.multiply(BigDecimal.valueOf(qty));
        BigDecimal shippingAmount = goodsAmount.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : SHIPPING_FEE;
        BigDecimal totalAmount = goodsAmount.add(shippingAmount);

        String orderNo = GenUtil.genOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType("seckill");
        order.setGroupBuyId(activity.getId());
        order.setBusinessType(BusinessType.MALL.getCode());
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(goodsAmount);
        order.setShippingAmount(shippingAmount);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setRemark(bo.getRemark());
        order.setPayMethod("wxpay");
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(buildAddressText(address));
        }
        iMallOrderService.save(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setOrderNo(orderNo);
        item.setProductId(activity.getProductId());
        item.setProductCode(activity.getProductCode());
        item.setProductName(StringUtils.defaultIfBlank(activity.getProductName(), activity.getName()) + "（秒杀）");
        item.setProductImage(activity.getImage());
        item.setPrice(unitPrice);
        item.setQuantity(qty);
        item.setSubtotal(goodsAmount);
        iOrderItemService.save(item);

        return buildResult(order);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onPaymentSuccess(String orderNo) {
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, orderNo).last("LIMIT 1"));
        if (order == null || order.getGroupBuyId() == null) {
            return;
        }
        GroupMember member = iGroupMemberService.getOne(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getOrderNo, orderNo).last("LIMIT 1"));
        if (member == null) {
            return;
        }
        if (member.getStatus() != null && member.getStatus() >= 1) {
            return;
        }
        GroupMember update = new GroupMember();
        update.setId(member.getId());
        update.setStatus(1);
        update.setJoinTime(LocalDateTime.now());
        iGroupMemberService.updateById(update);

        GroupBuy activity = iGroupBuyService.getById(order.getGroupBuyId());
        if (activity != null) {
            GroupBuy actUpdate = new GroupBuy();
            actUpdate.setId(activity.getId());
            actUpdate.setSold((activity.getSold() == null ? 0 : activity.getSold()) + 1);
            iGroupBuyService.updateById(actUpdate);

            long paidCount = iGroupMemberService.count(new QueryWrapper<GroupMember>().lambda()
                    .eq(GroupMember::getGroupBuyId, activity.getId())
                    .eq(GroupMember::getStatus, 1));
            if (paidCount >= (activity.getGroupSize() == null ? 2 : activity.getGroupSize())) {
                List<GroupMember> paidMembers = iGroupMemberService.list(new QueryWrapper<GroupMember>().lambda()
                        .eq(GroupMember::getGroupBuyId, activity.getId())
                        .eq(GroupMember::getStatus, 1));
                for (GroupMember m : paidMembers) {
                    GroupMember success = new GroupMember();
                    success.setId(m.getId());
                    success.setStatus(2);
                    iGroupMemberService.updateById(success);
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onSeckillPaymentSuccess(String orderNo) {
        MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, orderNo).last("LIMIT 1"));
        if (order == null || order.getGroupBuyId() == null) {
            return;
        }
        GroupBuy activity = iGroupBuyService.getById(order.getGroupBuyId());
        if (activity == null || !"seckill".equals(activity.getType())) {
            return;
        }
        int sold = activity.getSeckillSold() == null ? 0 : activity.getSeckillSold();
        Integer total = activity.getSeckillTotal();
        if (total != null && sold >= total) {
            throw new BizException("秒杀库存不足，无法完成支付入账");
        }
        GroupBuy actUpdate = new GroupBuy();
        actUpdate.setId(activity.getId());
        actUpdate.setSeckillSold(sold + 1);
        actUpdate.setSold((activity.getSold() == null ? 0 : activity.getSold()) + 1);
        iGroupBuyService.updateById(actUpdate);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void dissolve(GroupBuyInfoBo bo) {
        if (bo == null || bo.getId() == null) {
            throw new BizException("活动ID不能为空");
        }
        GroupBuy activity = iGroupBuyService.getById(bo.getId());
        if (activity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!"group".equals(activity.getType())) {
            throw new BizException("仅拼团活动支持解散退款");
        }
        failGroupBuy(activity, "管理端手动解散");
    }

    @Override
    public int closeExpiredGroups() {
        List<GroupBuy> actives = iGroupBuyService.list(new QueryWrapper<GroupBuy>().lambda()
                .eq(GroupBuy::getType, "group")
                .eq(GroupBuy::getStatus, 1));
        int closed = 0;
        LocalDateTime now = LocalDateTime.now();
        for (GroupBuy activity : actives) {
            if (!shouldAutoFail(activity, now)) {
                continue;
            }
            try {
                self.closeOneExpired(activity.getId());
                closed++;
            } catch (Exception e) {
                log.error("自动关团失败 activityId={}, err={}", activity.getId(), e.getMessage(), e);
            }
        }
        return closed;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void closeOneExpired(Long id) {
        GroupBuy activity = iGroupBuyService.getById(id);
        if (activity == null || !"group".equals(activity.getType())) {
            return;
        }
        if (!shouldAutoFail(activity, LocalDateTime.now())) {
            return;
        }
        failGroupBuy(activity, "超时未成团");
    }

    private boolean shouldAutoFail(GroupBuy activity, LocalDateTime now) {
        long successCount = iGroupMemberService.count(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, activity.getId())
                .eq(GroupMember::getStatus, MEMBER_SUCCESS));
        if (successCount > 0) {
            return false;
        }
        long openMembers = iGroupMemberService.count(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, activity.getId())
                .in(GroupMember::getStatus, MEMBER_PENDING, MEMBER_PAID));
        if (openMembers == 0) {
            // 无人参与但活动已过结束时间 → 仅结束活动
            return activity.getEndTime() != null && now.isAfter(activity.getEndTime());
        }
        if (activity.getEndTime() != null && now.isAfter(activity.getEndTime())) {
            return true;
        }
        GroupMember earliestPaid = iGroupMemberService.getOne(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, activity.getId())
                .eq(GroupMember::getStatus, MEMBER_PAID)
                .orderByAsc(GroupMember::getJoinTime)
                .last("LIMIT 1"));
        if (earliestPaid == null || earliestPaid.getJoinTime() == null) {
            return false;
        }
        return now.isAfter(earliestPaid.getJoinTime().plusHours(GROUP_TTL_HOURS));
    }

    @Transactional(rollbackFor = Exception.class)
    protected void failGroupBuy(GroupBuy activity, String reason) {
        long successCount = iGroupMemberService.count(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, activity.getId())
                .eq(GroupMember::getStatus, MEMBER_SUCCESS));
        if (successCount > 0) {
            throw new BizException("该拼团已成团，不可解散");
        }
        List<GroupMember> members = iGroupMemberService.list(new QueryWrapper<GroupMember>().lambda()
                .eq(GroupMember::getGroupBuyId, activity.getId())
                .in(GroupMember::getStatus, MEMBER_PENDING, MEMBER_PAID));
        String activityName = StringUtils.defaultIfBlank(activity.getName(), "拼团活动");
        for (GroupMember member : members) {
            failMember(member, activityName, reason);
        }
        GroupBuy update = new GroupBuy();
        update.setId(activity.getId());
        update.setStatus(2);
        iGroupBuyService.updateById(update);
        log.info("拼团解散完成 activityId={}, reason={}, members={}", activity.getId(), reason, members.size());
    }

    private void failMember(GroupMember member, String activityName, String reason) {
        if (member.getStatus() != null && member.getStatus() == MEMBER_PAID) {
            MallOrder order = null;
            if (StringUtils.isNotBlank(member.getOrderNo())) {
                order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                        .eq(MallOrder::getOrderNo, member.getOrderNo()).last("LIMIT 1"));
            }
            if (order != null && !Objects.equals(order.getStatus(), OrderStatus.CANCELLED.getCode())) {
                refundGroupOrder(order, reason);
                MallOrder orderUpdate = new MallOrder();
                orderUpdate.setId(order.getId());
                orderUpdate.setStatus(OrderStatus.CANCELLED.getCode());
                iMallOrderService.updateById(orderUpdate);
                if (member.getUserId() != null) {
                    notificationTemplateService.sendGroupBuyFailed(member.getUserId(), order.getOrderNo(), activityName);
                }
            }
        } else if (member.getStatus() != null && member.getStatus() == MEMBER_PENDING) {
            if (StringUtils.isNotBlank(member.getOrderNo())) {
                MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                        .eq(MallOrder::getOrderNo, member.getOrderNo()).last("LIMIT 1"));
                if (order != null && Objects.equals(order.getStatus(), OrderStatus.PENDING_PAY.getCode())) {
                    MallOrder orderUpdate = new MallOrder();
                    orderUpdate.setId(order.getId());
                    orderUpdate.setStatus(OrderStatus.CANCELLED.getCode());
                    iMallOrderService.updateById(orderUpdate);
                }
            }
        }
        GroupMember memberUpdate = new GroupMember();
        memberUpdate.setId(member.getId());
        memberUpdate.setStatus(MEMBER_FAILED);
        iGroupMemberService.updateById(memberUpdate);
    }

    private void refundGroupOrder(MallOrder order, String reason) {
        if (order.getPayAmount() == null || order.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        String channel = PayMethodUtils.resolveRefundChannel(order.getPayMethod());
        if (channel == null) {
            log.info("拼团退款跳过渠道退款（非微信/支付宝）orderNo={}, payMethod={}",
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
            refundRequest.setReason(StringUtils.defaultIfBlank(reason, "拼团失败退款"));
            iPayService.refund(refundRequest);
        } catch (Exception e) {
            log.warn("拼团退款调用失败（订单仍会取消）orderNo={}, channel={}, err={}",
                    order.getOrderNo(), channel, e.getMessage());
        }
    }

    @Override
    public void saveInfo(GroupBuySaveBo bo) {
        if (StringUtils.isBlank(bo.getName())) {
            throw new BizException("活动名称不能为空");
        }
        if (StringUtils.isBlank(bo.getActivityCode())) {
            bo.setActivityCode("GB" + com.sqx.common.core.utils.GenUtil.genOrderNo());
        }
        long exists = iGroupBuyService.count(new QueryWrapper<GroupBuy>().lambda()
                .eq(GroupBuy::getActivityCode, bo.getActivityCode()));
        if (exists > 0) {
            throw new BizException("活动编码已存在");
        }
        GroupBuy entity = new GroupBuy();
        BeanUtils.copyProperties(bo, entity);
        fillProductFields(entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getGroupSize() == null) {
            entity.setGroupSize(2);
        }
        if (entity.getSold() == null) {
            entity.setSold(0);
        }
        iGroupBuyService.save(entity);
    }

    @Override
    public IPage<GroupBuyListVo> adminPage(GroupBuyPageBo bo) {
        Page<GroupBuy> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<GroupBuy> qw = new QueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getActivityCode())) {
            qw.lambda().like(GroupBuy::getActivityCode, bo.getActivityCode());
        }
        if (StringUtils.isNotBlank(bo.getName())) {
            qw.lambda().like(GroupBuy::getName, bo.getName());
        }
        if (StringUtils.isNotBlank(bo.getType())) {
            qw.lambda().eq(GroupBuy::getType, bo.getType());
        }
        if (bo.getStatus() != null) {
            qw.lambda().eq(GroupBuy::getStatus, bo.getStatus());
        }
        qw.lambda().orderByDesc(GroupBuy::getId);
        return iGroupBuyService.page(page, qw).convert(this::toListVo);
    }

    @Override
    public GroupBuyDetailVo adminInfo(GroupBuyInfoBo bo) {
        GroupBuy entity = iGroupBuyService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toDetailVo(entity);
    }

    @Override
    public void updateInfo(GroupBuyUpdateBo bo) {
        GroupBuy entity = iGroupBuyService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        BeanUtils.copyProperties(bo, entity);
        fillProductFields(entity);
        iGroupBuyService.updateById(entity);
    }

    @Override
    public void delete(GroupBuyInfoBo bo) {
        iGroupBuyService.removeById(bo.getId());
    }

    private GroupBuy getActiveGroupBuy(Long id) {
        GroupBuy entity = iGroupBuyService.getById(id);
        if (entity == null || !Objects.equals(entity.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        LocalDateTime now = LocalDateTime.now();
        if (entity.getStartTime() != null && now.isBefore(entity.getStartTime())) {
            throw new BizException("活动尚未开始");
        }
        if (entity.getEndTime() != null && now.isAfter(entity.getEndTime())) {
            throw new BizException("拼团活动已结束");
        }
        return entity;
    }

    private GroupBuy getActiveSeckill(Long id) {
        GroupBuy entity = getActiveGroupBuy(id);
        if (!"seckill".equals(entity.getType())) {
            throw new BizException("该活动不支持秒杀下单");
        }
        return entity;
    }

    private void fillProductFields(GroupBuy entity) {
        if (entity.getProductId() == null) {
            return;
        }
        Product product = iProductService.getById(entity.getProductId());
        if (product != null) {
            entity.setProductCode(product.getProductCode());
            entity.setProductName(product.getName());
            if (StringUtils.isBlank(entity.getImage())) {
                entity.setImage(product.getCoverImage());
            }
            if (entity.getOriginalPrice() == null) {
                entity.setOriginalPrice(product.getOriginPrice());
            }
        }
    }

    private UserAddress resolveAddress(Long userId, Long addressId) {
        if (addressId != null) {
            UserAddress address = iUserAddressService.getById(addressId);
            if (address == null || !userId.equals(address.getUserId())) {
                throw new BizException(AppError.ADDRESS_NOT_FOUND);
            }
            return address;
        }
        UserAddress address = iUserAddressService.getOne(new QueryWrapper<UserAddress>().lambda()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1)
                .last("LIMIT 1"));
        if (address == null) {
            throw new BizException("请先添加收货地址");
        }
        return address;
    }

    private int resolveQty(CreateOrderBo bo) {
        if (bo.getItems() != null && !bo.getItems().isEmpty()) {
            Integer qty = bo.getItems().get(0).effectiveQty();
            return qty == null || qty < 1 ? 1 : qty;
        }
        if (bo.getQuantity() != null && bo.getQuantity() > 0) {
            return bo.getQuantity();
        }
        return 1;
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

    private CreateOrderResultVo buildResult(MallOrder order) {
        CreateOrderResultVo vo = new CreateOrderResultVo();
        vo.setOrderId(order.getOrderNo());
        vo.setGoodsAmount(order.getGoodsAmount());
        vo.setShippingAmount(order.getShippingAmount());
        vo.setCouponAmount(order.getCouponAmount());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPayAmount(order.getPayAmount());
        return vo;
    }

    private GroupBuyListVo toListVo(GroupBuy entity) {
        GroupBuyListVo vo = new GroupBuyListVo();
        vo.setId(entity.getId());
        vo.setActivityCode(entity.getActivityCode());
        vo.setName(entity.getName());
        vo.setType(entity.getType());
        vo.setImage(entity.getImage());
        vo.setProductId(entity.getProductId());
        vo.setOriginalPrice(entity.getOriginalPrice());
        vo.setGroupPrice(entity.getGroupPrice());
        vo.setSeckillPrice(entity.getSeckillPrice());
        vo.setGroupSize(entity.getGroupSize());
        vo.setSold(entity.getSold());
        vo.setTotal(entity.getSeckillTotal());
        vo.setStatus(entity.getStatus());
        vo.setEndTime(entity.getEndTime());
        return vo;
    }

    private GroupBuyDetailVo toDetailVo(GroupBuy entity) {
        GroupBuyDetailVo vo = new GroupBuyDetailVo();
        BeanUtils.copyProperties(toListVo(entity), vo);
        vo.setGroupPrice(entity.getGroupPrice());
        return vo;
    }

    private GroupMemberVo toMemberVo(GroupMember member) {
        GroupMemberVo vo = new GroupMemberVo();
        vo.setUserId(member.getUserId());
        vo.setUserName(member.getUserName());
        vo.setAvatar(member.getAvatar());
        return vo;
    }
}
