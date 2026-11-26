package com.sqx.app.servicefulfillment.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.communitybase.address.db.service.IUserAddressService;
import com.sqx.app.communitybase.address.domain.entity.UserAddress;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.db.service.IOrderItemService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.domain.entity.OrderItem;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.servicefulfillment.service.db.service.IServiceBookingService;
import com.sqx.app.servicefulfillment.service.db.service.IServiceItemService;
import com.sqx.app.servicefulfillment.service.db.service.IServiceTimeSlotService;
import com.sqx.app.servicefulfillment.service.domain.bo.*;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceBooking;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceItem;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceTimeSlot;
import com.sqx.app.servicefulfillment.service.domain.vo.*;
import com.sqx.app.servicefulfillment.service.service.ServiceBookingBizService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ServiceBookingBizServiceImpl implements ServiceBookingBizService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private IServiceItemService iServiceItemService;
    @Resource
    private IServiceTimeSlotService iServiceTimeSlotService;
    @Resource
    private IServiceBookingService iServiceBookingService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IUserAddressService iUserAddressService;
    @Resource
    private NotificationTemplateService notificationTemplateService;

    @Override
    public List<ServiceItemVo> items(Long communityId) {
        if (communityId == null) {
            return Collections.emptyList();
        }
        List<ServiceItem> list = iServiceItemService.list(new QueryWrapper<ServiceItem>().lambda()
                .eq(ServiceItem::getStatus, 1)
                .eq(ServiceItem::getCommunityId, communityId)
                .orderByAsc(ServiceItem::getSort)
                .orderByDesc(ServiceItem::getId));
        return list.stream().map(this::toItemVo).collect(Collectors.toList());
    }

    @Override
    public List<ServiceSlotVo> slots(Long serviceId, String date) {
        if (StringUtils.isBlank(date)) {
            date = LocalDate.now().format(DATE_FMT);
        }
        LocalDate bookDate = LocalDate.parse(date, DATE_FMT);
        List<ServiceTimeSlot> slots = iServiceTimeSlotService.list(new QueryWrapper<ServiceTimeSlot>().lambda()
                .eq(ServiceTimeSlot::getStatus, 1)
                .orderByAsc(ServiceTimeSlot::getSort));
        return slots.stream().map(slot -> {
            ServiceSlotVo vo = new ServiceSlotVo();
            vo.setId(slot.getId());
            vo.setTime(slot.getTimeLabel());
            long booked = iServiceBookingService.count(new QueryWrapper<ServiceBooking>().lambda()
                    .eq(ServiceBooking::getSlotId, slot.getId())
                    .eq(ServiceBooking::getBookDate, bookDate)
                    .in(ServiceBooking::getStatus, 1, 2, 3, 4));
            int max = slot.getMaxCapacity() == null ? 5 : slot.getMaxCapacity();
            vo.setFull(booked >= max);
            return vo;
        }).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CreateOrderResultVo book(Long userId, ServiceBookBo bo) {
        ServiceItem item = iServiceItemService.getById(bo.getServiceId());
        if (item == null || !Objects.equals(item.getStatus(), 1)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ServiceTimeSlot slot = iServiceTimeSlotService.getById(bo.getSlotId());
        if (slot == null || !Objects.equals(slot.getStatus(), 1)) {
            throw new BizException("服务时段不存在");
        }
        LocalDate bookDate = LocalDate.parse(bo.getBookDate(), DATE_FMT);
        long booked = iServiceBookingService.count(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getSlotId, slot.getId())
                .eq(ServiceBooking::getBookDate, bookDate)
                .in(ServiceBooking::getStatus, 1, 2, 3, 4));
        int max = slot.getMaxCapacity() == null ? 5 : slot.getMaxCapacity();
        if (booked >= max) {
            throw new BizException("该时段预约已满");
        }

        UserEntity user = iUserService.getById(userId);
        if (user == null || user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再预约上门服务");
        }
        if (!Objects.equals(item.getCommunityId(), user.getCommunityId())) {
            throw new BizException("该服务不属于您所在社区");
        }
        UserAddress address = resolveAddress(userId, bo.getAddressId());
        BigDecimal amount = calcAmount(item);

        String orderNo = GenUtil.genOrderNo();
        String bookingNo = "BK" + orderNo.substring(Math.max(0, orderNo.length() - 10));

        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType("service");
        order.setBusinessType("service");
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(amount);
        order.setShippingAmount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setTotalAmount(amount);
        order.setPayAmount(amount);
        order.setRemark(bo.getRemark());
        order.setPayMethod("wxpay");
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverAddress(buildAddressText(address));
        }
        iMallOrderService.save(order);

        OrderItem orderItem = new OrderItem();
        orderItem.setOrderId(order.getId());
        orderItem.setOrderNo(orderNo);
        orderItem.setProductId(item.getId());
        orderItem.setProductCode(item.getServiceCode());
        orderItem.setProductName(item.getName());
        orderItem.setProductImage(item.getIcon());
        orderItem.setSpecLabel(slot.getTimeLabel() + " " + bookDate);
        orderItem.setPrice(amount);
        orderItem.setQuantity(1);
        orderItem.setSubtotal(amount);
        iOrderItemService.save(orderItem);

        ServiceBooking booking = new ServiceBooking();
        booking.setBookingNo(bookingNo);
        booking.setOrderNo(orderNo);
        booking.setUserId(userId);
        booking.setCommunityId(user.getCommunityId());
        booking.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
        booking.setUserPhone(user.getPhone());
        booking.setServiceId(item.getId());
        booking.setServiceCode(item.getServiceCode());
        booking.setServiceName(item.getName());
        booking.setSlotId(slot.getId());
        booking.setSlotLabel(slot.getTimeLabel());
        booking.setBookDate(bookDate);
        if (address != null) {
            booking.setContactName(address.getReceiverName());
            booking.setContactPhone(address.getReceiverPhone());
            booking.setContactAddress(buildAddressText(address));
        }
        booking.setStatus(1);
        booking.setRemark(bo.getRemark());
        iServiceBookingService.save(booking);

        CreateOrderResultVo vo = new CreateOrderResultVo();
        vo.setOrderId(orderNo);
        vo.setGoodsAmount(amount);
        vo.setShippingAmount(BigDecimal.ZERO);
        vo.setCouponAmount(BigDecimal.ZERO);
        vo.setTotalAmount(amount);
        vo.setPayAmount(amount);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void accept(ServiceAcceptBo bo) {
        ServiceBooking booking = findBooking(bo.getBookingNo(), bo.getOrderNo());
        if (booking == null) {
            throw new BizException("预约单不存在");
        }
        if (!Objects.equals(booking.getStatus(), 2)) {
            throw new BizException("预约单状态不可派单");
        }
        String staffName = bo.getStaffName();
        String staffPhone = bo.getStaffPhone();
        Long staffUserId = bo.getStaffUserId();
        if (staffUserId != null) {
            UserEntity staff = iUserService.getById(staffUserId);
            if (staff == null) {
                throw new BizException("上门员账号不存在");
            }
            if (!Objects.equals(staff.getIsServiceStaff(), 1)) {
                throw new BizException("所选用户不是上门员");
            }
            if (StringUtils.isBlank(staffName)) {
                staffName = StringUtils.defaultIfBlank(staff.getRealName(), staff.getUserName());
            }
            if (StringUtils.isBlank(staffPhone)) {
                staffPhone = staff.getPhone();
            }
        }
        if (StringUtils.isBlank(staffName) || StringUtils.isBlank(staffPhone)) {
            throw new BizException("服务人员姓名和电话不能为空");
        }
        ServiceBooking update = new ServiceBooking();
        update.setId(booking.getId());
        update.setStatus(3);
        update.setStaffName(staffName);
        update.setStaffPhone(staffPhone);
        update.setStaffUserId(staffUserId);
        update.setDispatchTime(LocalDateTime.now());
        iServiceBookingService.updateById(update);

        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, booking.getOrderNo())
                .last("LIMIT 1"));
        if (mallOrder != null) {
            notificationTemplateService.sendServiceDispatched(mallOrder.getUserId(), booking.getOrderNo(),
                    booking.getServiceName(), staffName, booking.getSlotLabel());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submitReview(Long userId, ServiceReviewBo bo) {
        ServiceBooking booking = iServiceBookingService.getOne(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getOrderNo, bo.getOrderId())
                .eq(ServiceBooking::getUserId, userId)
                .last("LIMIT 1"));
        if (booking == null) {
            throw new BizException("预约单不存在");
        }
        if (booking.getReviewScore() != null) {
            throw new BizException("该订单已评价");
        }
        // 员工完成后再评价：status=4 已完成；兼容历史已派单(3)/服务中(5)
        Integer st = booking.getStatus();
        if (st == null || (st != 4 && st != 3 && st != 5)) {
            throw new BizException("服务未完成，暂不可评价");
        }
        ServiceBooking update = new ServiceBooking();
        update.setId(booking.getId());
        update.setReviewScore(bo.getScore());
        update.setReviewContent(StringUtils.defaultString(bo.getContent()));
        update.setReviewTime(LocalDateTime.now());
        if (st != 4) {
            update.setStatus(4);
            if (booking.getCompleteTime() == null) {
                update.setCompleteTime(LocalDateTime.now());
            }
        }
        iServiceBookingService.updateById(update);

        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, booking.getOrderNo())
                .last("LIMIT 1"));
        if (mallOrder != null && !Objects.equals(mallOrder.getStatus(), OrderStatus.COMPLETED.getCode())) {
            MallOrder orderUpdate = new MallOrder();
            orderUpdate.setId(mallOrder.getId());
            orderUpdate.setStatus(OrderStatus.COMPLETED.getCode());
            orderUpdate.setConfirmTime(LocalDateTime.now());
            iMallOrderService.updateById(orderUpdate);
        }
    }

    @Override
    public ServiceReviewVo reviewDetail(Long userId, String orderId) {
        ServiceBooking booking = iServiceBookingService.getOne(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getOrderNo, orderId)
                .eq(ServiceBooking::getUserId, userId)
                .last("LIMIT 1"));
        if (booking == null || booking.getReviewScore() == null) {
            return null;
        }
        ServiceReviewVo vo = new ServiceReviewVo();
        vo.setOrderId(booking.getOrderNo());
        vo.setServiceName(booking.getServiceName());
        vo.setScore(booking.getReviewScore());
        vo.setContent(booking.getReviewContent());
        vo.setReviewTime(booking.getReviewTime());
        vo.setStaffName(booking.getStaffName());
        return vo;
    }

    @Override
    public boolean hasReviewed(String orderNo) {
        ServiceBooking booking = iServiceBookingService.getOne(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getOrderNo, orderNo)
                .last("LIMIT 1"));
        return booking != null && booking.getReviewScore() != null;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onPaymentSuccess(String orderNo) {
        ServiceBooking booking = iServiceBookingService.getOne(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (booking == null || !Objects.equals(booking.getStatus(), 1)) {
            return;
        }
        ServiceBooking update = new ServiceBooking();
        update.setId(booking.getId());
        update.setStatus(2);
        iServiceBookingService.updateById(update);

        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (mallOrder != null) {
            notificationTemplateService.sendServicePaid(mallOrder.getUserId(), orderNo,
                    booking.getServiceName(), booking.getBookDate() + " " + booking.getSlotLabel());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveItem(ServiceItemSaveBo bo) {
        if (bo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        ServiceItem item = new ServiceItem();
        BeanUtils.copyProperties(bo, item);
        item.setServiceCode(StringUtils.defaultIfBlank(bo.getServiceCode(), "SVC" + System.currentTimeMillis()));
        item.setStatus(bo.getStatus() == null ? 1 : bo.getStatus());
        item.setSort(bo.getSort() == null ? 0 : bo.getSort());
        item.setDurationHours(bo.getDurationHours() == null ? 2 : bo.getDurationHours());
        iServiceItemService.save(item);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateItem(ServiceItemUpdateBo bo) {
        ServiceItem existing = iServiceItemService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ServiceItem item = new ServiceItem();
        BeanUtils.copyProperties(bo, item);
        iServiceItemService.updateById(item);
    }

    @Override
    public IPage<ServiceItemAdminVo> adminItemPage(ServiceItemPageBo bo) {
        Page<ServiceItem> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<ServiceItem> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getName()), ServiceItem::getName, bo.getName())
                .eq(StringUtils.isNotBlank(bo.getServiceCode()), ServiceItem::getServiceCode, bo.getServiceCode())
                .eq(bo.getStatus() != null, ServiceItem::getStatus, bo.getStatus())
                .eq(bo.getCommunityId() != null, ServiceItem::getCommunityId, bo.getCommunityId())
                .orderByAsc(ServiceItem::getSort)
                .orderByDesc(ServiceItem::getId);
        return iServiceItemService.page(page, qw).convert(this::toAdminItemVo);
    }

    @Override
    public ServiceItemAdminVo adminItemInfo(ServiceItemInfoBo bo) {
        ServiceItem item = iServiceItemService.getById(bo.getId());
        if (item == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toAdminItemVo(item);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteItem(ServiceItemInfoBo bo) {
        ServiceItem item = iServiceItemService.getById(bo.getId());
        if (item == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ServiceItem update = new ServiceItem();
        update.setId(item.getId());
        update.setStatus(0);
        iServiceItemService.updateById(update);
    }

    @Override
    public IPage<ServiceBookingVo> adminBookingPage(ServiceBookingPageBo bo) {
        Page<ServiceBooking> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<ServiceBooking> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(StringUtils.isNotBlank(bo.getBookingNo()), ServiceBooking::getBookingNo, bo.getBookingNo())
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), ServiceBooking::getOrderNo, bo.getOrderNo())
                .like(StringUtils.isNotBlank(bo.getServiceName()), ServiceBooking::getServiceName, bo.getServiceName())
                .eq(StringUtils.isNotBlank(bo.getBookDate()), ServiceBooking::getBookDate, bo.getBookDate())
                .eq(bo.getStatus() != null, ServiceBooking::getStatus, bo.getStatus())
                .eq(bo.getCommunityId() != null, ServiceBooking::getCommunityId, bo.getCommunityId())
                .orderByDesc(ServiceBooking::getCreateTime);
        return iServiceBookingService.page(page, qw).convert(this::toBookingVo);
    }

    @Override
    public List<ServiceStaffStatsVo> adminStaffStats() {
        List<ServiceBooking> list = iServiceBookingService.list(new QueryWrapper<ServiceBooking>().lambda()
                .isNotNull(ServiceBooking::getStaffName)
                .ne(ServiceBooking::getStaffName, ""));
        Map<String, List<ServiceBooking>> grouped = new LinkedHashMap<>();
        for (ServiceBooking booking : list) {
            String key = booking.getStaffName() + "\0" + StringUtils.defaultString(booking.getStaffPhone());
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(booking);
        }
        List<ServiceStaffStatsVo> result = new ArrayList<>();
        for (List<ServiceBooking> group : grouped.values()) {
            ServiceBooking sample = group.get(0);
            ServiceStaffStatsVo vo = new ServiceStaffStatsVo();
            vo.setStaffName(sample.getStaffName());
            vo.setStaffPhone(sample.getStaffPhone());
            vo.setBookingCount(group.size());
            List<Integer> scores = group.stream()
                    .map(ServiceBooking::getReviewScore)
                    .filter(Objects::nonNull)
                    .filter(s -> s >= 1 && s <= 5)
                    .collect(Collectors.toList());
            vo.setReviewCount(scores.size());
            if (scores.isEmpty()) {
                vo.setAvgScore(null);
            } else {
                double avg = scores.stream().mapToInt(Integer::intValue).average().orElse(0);
                vo.setAvgScore(BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP));
            }
            result.add(vo);
        }
        result.sort(Comparator
                .comparing(ServiceStaffStatsVo::getAvgScore, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ServiceStaffStatsVo::getBookingCount, Comparator.reverseOrder()));
        return result;
    }

    private ServiceBooking findBooking(String bookingNo, String orderNo) {
        if (StringUtils.isNotBlank(bookingNo)) {
            return iServiceBookingService.getOne(new QueryWrapper<ServiceBooking>().lambda()
                    .eq(ServiceBooking::getBookingNo, bookingNo)
                    .last("LIMIT 1"));
        }
        return iServiceBookingService.getOne(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getOrderNo, orderNo)
                .last("LIMIT 1"));
    }

    private BigDecimal calcAmount(ServiceItem item) {
        if ("h".equals(item.getUnit())) {
            int hours = item.getDurationHours() == null ? 2 : item.getDurationHours();
            return item.getPrice().multiply(BigDecimal.valueOf(hours));
        }
        return item.getPrice();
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

    private ServiceItemVo toItemVo(ServiceItem item) {
        ServiceItemVo vo = new ServiceItemVo();
        vo.setId(item.getId());
        vo.setServiceCode(item.getServiceCode());
        vo.setName(item.getName());
        vo.setIcon(item.getIcon());
        vo.setPrice(item.getPrice());
        vo.setUnit(item.getUnit());
        vo.setDescription(item.getDescription());
        return vo;
    }

    private ServiceItemAdminVo toAdminItemVo(ServiceItem item) {
        ServiceItemAdminVo vo = new ServiceItemAdminVo();
        BeanUtils.copyProperties(item, vo);
        return vo;
    }

    private ServiceBookingVo toBookingVo(ServiceBooking booking) {
        ServiceBookingVo vo = new ServiceBookingVo();
        BeanUtils.copyProperties(booking, vo);
        vo.setStatusName(bookingStatusName(booking.getStatus()));
        MallOrder mallOrder = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                .eq(MallOrder::getOrderNo, booking.getOrderNo())
                .last("LIMIT 1"));
        if (mallOrder != null) {
            vo.setOrderStatus(mallOrder.getStatus());
            vo.setOrderStatusName(OrderStatus.descOf(mallOrder.getStatus()));
            vo.setPayAmount(mallOrder.getPayAmount());
        }
        return vo;
    }

    private String bookingStatusName(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0:
                return "已取消";
            case 1:
                return "待支付";
            case 2:
                return "待派单";
            case 3:
                return "已派单";
            case 5:
                return "服务中";
            case 4:
                return "已完成";
            default:
                return "";
        }
    }
}
