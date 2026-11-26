package com.sqx.app.workbench.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consultation.db.service.IConsultChatService;
import com.sqx.app.consultation.db.service.IConsultationService;
import com.sqx.app.consultation.db.service.IDoctorService;
import com.sqx.app.consultation.domain.entity.ConsultChat;
import com.sqx.app.consultation.domain.entity.Consultation;
import com.sqx.app.consultation.domain.entity.Doctor;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.app.consultation.support.ConsultCommunicateHelper;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.servicefulfillment.service.db.service.IServiceBookingService;
import com.sqx.app.servicefulfillment.service.domain.entity.ServiceBooking;
import com.sqx.app.workbench.domain.bo.ConsultChatSendBo;
import com.sqx.app.workbench.domain.bo.ConsultationCompleteBo;
import com.sqx.app.workbench.domain.bo.ServiceTaskActionBo;
import com.sqx.app.workbench.domain.vo.ConsultChatPageVo;
import com.sqx.app.workbench.domain.vo.ConsultChatVo;
import com.sqx.app.workbench.domain.vo.WorkbenchRolesVo;
import com.sqx.app.workbench.domain.vo.WorkbenchTaskVo;
import com.sqx.app.workbench.service.WorkbenchService;
import com.sqx.app.workbench.support.ConsultChatWebSocketPushService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WorkbenchServiceImpl implements WorkbenchService {

    private static final int CONSULT_STATUS_BOOKED = 3;
    private static final int CONSULT_STATUS_DONE = 4;

    private static final int BOOKING_DISPATCHED = 3;
    private static final int BOOKING_IN_SERVICE = 5;
    private static final int BOOKING_DONE = 4;

    @Resource
    private IUserService iUserService;
    @Resource
    private IDoctorService iDoctorService;
    @Resource
    private IConsultationService iConsultationService;
    @Resource
    private ConsultationService consultationService;
    @Resource
    private IConsultChatService iConsultChatService;
    @Resource
    private IServiceBookingService iServiceBookingService;
    @Resource
    private ConsultChatWebSocketPushService consultChatWebSocketPushService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;

    @Override
    public WorkbenchRolesVo roles(Long userId) {
        UserEntity user = requireUser(userId);
        WorkbenchRolesVo vo = new WorkbenchRolesVo();
        boolean isDoctor = Objects.equals(user.getIsDoctor(), 1);
        boolean isStaff = Objects.equals(user.getIsServiceStaff(), 1);
        Long doctorId = null;
        if (isDoctor) {
            Doctor doctor = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                    .eq(Doctor::getUserId, userId)
                    .last("LIMIT 1"));
            if (doctor != null) {
                doctorId = doctor.getId();
            } else {
                // 仅勾选医生标识但未绑定档案：不当作可接诊医生
                isDoctor = false;
            }
        }
        vo.setIsDoctor(isDoctor);
        vo.setIsServiceStaff(isStaff);
        vo.setCommunityId(user.getCommunityId());
        vo.setStaffCommunityId(user.getStaffCommunityId());
        vo.setDoctorId(doctorId);
        vo.setDoctorConsultChatUnread(countDoctorConsultUnread(userId, doctorId));
        vo.setPatientConsultChatUnread(countPatientConsultUnread(userId));
        if (isDoctor) {
            ReferralUserCommission commission = iReferralUserCommissionService.getByUserId(userId);
            vo.setWithdrawable(commission == null || commission.getCommission() == null
                    ? BigDecimal.ZERO : commission.getCommission());
        }
        return vo;
    }

    private int countDoctorConsultUnread(Long userId, Long doctorId) {
        if (doctorId == null) {
            return 0;
        }
        List<Long> consultIds = iConsultationService.list(new QueryWrapper<Consultation>().lambda()
                        .select(Consultation::getId)
                        .eq(Consultation::getBookDoctorId, doctorId))
                .stream()
                .map(Consultation::getId)
                .collect(Collectors.toList());
        return sumUnread(userId, consultIds);
    }

    private int countPatientConsultUnread(Long userId) {
        List<Long> consultIds = iConsultationService.list(new QueryWrapper<Consultation>().lambda()
                        .select(Consultation::getId)
                        .eq(Consultation::getUserId, userId)
                        .isNotNull(Consultation::getBookDoctorId))
                .stream()
                .map(Consultation::getId)
                .collect(Collectors.toList());
        return sumUnread(userId, consultIds);
    }

    private int sumUnread(Long userId, List<Long> consultIds) {
        if (consultIds == null || consultIds.isEmpty()) {
            return 0;
        }
        return iConsultChatService.countUnreadByConsultIds(userId, consultIds).values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public List<WorkbenchTaskVo> tasks(Long userId, String tab) {
        UserEntity user = requireUser(userId);
        boolean isDoctor = Objects.equals(user.getIsDoctor(), 1);
        boolean isStaff = Objects.equals(user.getIsServiceStaff(), 1);
        if (!isDoctor && !isStaff) {
            throw new BizException("当前账号无履约角色");
        }

        List<WorkbenchTaskVo> list = new ArrayList<>();
        if (isDoctor) {
            list.addAll(loadConsultationTasks(userId));
        }
        if (isStaff) {
            list.addAll(loadServiceTasks(userId));
        }

        String filter = StringUtils.defaultIfBlank(tab, "all");
        if ("pending".equalsIgnoreCase(filter)) {
            list = list.stream().filter(t -> Boolean.TRUE.equals(t.getPending())).collect(Collectors.toList());
        } else if ("done".equalsIgnoreCase(filter)) {
            list = list.stream().filter(t -> !Boolean.TRUE.equals(t.getPending())).collect(Collectors.toList());
        }

        List<WorkbenchTaskVo> pending = list.stream()
                .filter(t -> Boolean.TRUE.equals(t.getPending()))
                .sorted(Comparator.comparing(WorkbenchTaskVo::getSlotStart, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        List<WorkbenchTaskVo> done = list.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getPending()))
                .sorted(Comparator.comparing(WorkbenchTaskVo::getCompleteTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        List<WorkbenchTaskVo> result = new ArrayList<>(pending.size() + done.size());
        result.addAll(pending);
        result.addAll(done);
        return result;
    }

    private List<WorkbenchTaskVo> loadConsultationTasks(Long userId) {
        Doctor doctor = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getUserId, userId)
                .last("LIMIT 1"));
        if (doctor == null) {
            return new ArrayList<>();
        }
        List<Consultation> consultations = iConsultationService.list(new QueryWrapper<Consultation>().lambda()
                .eq(Consultation::getBookDoctorId, doctor.getId())
                .in(Consultation::getStatus, CONSULT_STATUS_BOOKED, CONSULT_STATUS_DONE)
                .orderByAsc(Consultation::getBookTime));
        List<Long> consultIds = consultations.stream().map(Consultation::getId).collect(Collectors.toList());
        Map<Long, Integer> unreadMap = iConsultChatService.countUnreadByConsultIds(userId, consultIds);
        List<WorkbenchTaskVo> result = new ArrayList<>();
        for (Consultation c : consultations) {
            WorkbenchTaskVo vo = new WorkbenchTaskVo();
            vo.setType("consultation");
            vo.setId(c.getId());
            vo.setCode(c.getConsultCode());
            vo.setTitle("问诊预约");
            vo.setSubtitle(StringUtils.defaultIfBlank(c.getSymptomSummary(), c.getDescription()));
            vo.setStatus(c.getStatus());
            boolean pending = Objects.equals(c.getStatus(), CONSULT_STATUS_BOOKED);
            vo.setPending(pending);
            vo.setStatusName(pending ? "待就诊" : "已完成");
            vo.setSlotStart(c.getBookTime());
            vo.setCompleteTime(c.getCompleteTime());
            vo.setUserId(c.getUserId());
            UserEntity patient = iUserService.getById(c.getUserId());
            if (patient != null) {
                vo.setUserName(StringUtils.defaultIfBlank(patient.getRealName(), patient.getUserName()));
                vo.setContactName(vo.getUserName());
                vo.setContactPhone(patient.getPhone());
            }
            vo.setUnreadCount(unreadMap.getOrDefault(c.getId(), 0));
            vo.setPayAmount(c.getPayAmount());
            vo.setPayStatus(c.getPayStatus());
            boolean canCommunicate = ConsultCommunicateHelper.canCommunicate(c.getStatus(), c.getCompleteTime());
            vo.setCanCommunicate(canCommunicate);
            if (!pending) {
                vo.setDoctorAmount(c.getDoctorAmount());
                vo.setSettleStatus(c.getSettleStatus());
                vo.setSettleStatusName(resolveSettleStatusName(c.getSettleStatus()));
            }
            result.add(vo);
        }
        return result;
    }

    private String resolveSettleStatusName(Integer settleStatus) {
        if (Objects.equals(settleStatus, 1)) {
            return "可提现";
        }
        if (Objects.equals(settleStatus, 2)) {
            return "已结算";
        }
        return "未入账";
    }

    private List<WorkbenchTaskVo> loadServiceTasks(Long userId) {
        List<ServiceBooking> bookings = iServiceBookingService.list(new QueryWrapper<ServiceBooking>().lambda()
                .eq(ServiceBooking::getStaffUserId, userId)
                .in(ServiceBooking::getStatus, BOOKING_DISPATCHED, BOOKING_IN_SERVICE, BOOKING_DONE)
                .orderByAsc(ServiceBooking::getBookDate));
        List<WorkbenchTaskVo> result = new ArrayList<>();
        for (ServiceBooking b : bookings) {
            WorkbenchTaskVo vo = new WorkbenchTaskVo();
            vo.setType("service");
            vo.setId(b.getId());
            vo.setCode(b.getBookingNo());
            vo.setOrderNo(b.getOrderNo());
            vo.setTitle(b.getServiceName());
            vo.setSubtitle(b.getBookDate() + " " + StringUtils.defaultString(b.getSlotLabel()));
            vo.setStatus(b.getStatus());
            boolean pending = Objects.equals(b.getStatus(), BOOKING_DISPATCHED)
                    || Objects.equals(b.getStatus(), BOOKING_IN_SERVICE);
            vo.setPending(pending);
            vo.setStatusName(serviceStatusName(b.getStatus()));
            LocalDateTime slotStart = null;
            if (b.getBookDate() != null) {
                String startPart = parseSlotStart(b.getSlotLabel());
                try {
                    slotStart = LocalDateTime.parse(b.getBookDate() + "T" + startPart);
                } catch (Exception e) {
                    slotStart = b.getBookDate().atStartOfDay();
                }
            }
            vo.setSlotStart(slotStart);
            vo.setCompleteTime(b.getCompleteTime());
            vo.setContactName(b.getContactName());
            vo.setContactPhone(b.getContactPhone());
            vo.setAddress(b.getContactAddress());
            vo.setUserId(b.getUserId());
            vo.setUserName(b.getUserName());
            result.add(vo);
        }
        return result;
    }

    private String parseSlotStart(String slotLabel) {
        if (StringUtils.isBlank(slotLabel)) {
            return "00:00:00";
        }
        // e.g. 09:00-11:00
        String part = slotLabel.trim();
        int dash = part.indexOf('-');
        if (dash > 0) {
            part = part.substring(0, dash).trim();
        }
        if (part.length() == 5) {
            return part + ":00";
        }
        return part.length() >= 8 ? part.substring(0, 8) : "00:00:00";
    }

    private String serviceStatusName(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case BOOKING_DISPATCHED:
                return "已派单";
            case BOOKING_IN_SERVICE:
                return "服务中";
            case BOOKING_DONE:
                return "已完成";
            default:
                return "";
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void completeConsultation(Long userId, ConsultationCompleteBo bo) {
        requireDoctor(userId);
        Doctor doctor = requireLinkedDoctor(userId);
        Consultation consultation = iConsultationService.getById(bo.getConsultId());
        if (consultation == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(consultation.getBookDoctorId(), doctor.getId())) {
            throw new BizException("无权操作该问诊");
        }
        if (!Objects.equals(consultation.getStatus(), CONSULT_STATUS_BOOKED)) {
            throw new BizException("当前状态不可完成");
        }
        Consultation update = new Consultation();
        update.setId(consultation.getId());
        update.setStatus(CONSULT_STATUS_DONE);
        update.setCompleteTime(LocalDateTime.now());
        iConsultationService.updateById(update);
        consultationService.settleDoctorIncomeOnComplete(consultation.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void startService(Long userId, ServiceTaskActionBo bo) {
        requireStaff(userId);
        ServiceBooking booking = requireStaffBooking(userId, bo.getBookingId());
        if (!Objects.equals(booking.getStatus(), BOOKING_DISPATCHED)) {
            throw new BizException("仅已派单工单可开始服务");
        }
        ServiceBooking update = new ServiceBooking();
        update.setId(booking.getId());
        update.setStatus(BOOKING_IN_SERVICE);
        iServiceBookingService.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void completeService(Long userId, ServiceTaskActionBo bo) {
        requireStaff(userId);
        ServiceBooking booking = requireStaffBooking(userId, bo.getBookingId());
        if (!Objects.equals(booking.getStatus(), BOOKING_DISPATCHED)
                && !Objects.equals(booking.getStatus(), BOOKING_IN_SERVICE)) {
            throw new BizException("当前状态不可完成");
        }
        LocalDateTime now = LocalDateTime.now();
        ServiceBooking update = new ServiceBooking();
        update.setId(booking.getId());
        update.setStatus(BOOKING_DONE);
        update.setCompleteTime(now);
        iServiceBookingService.updateById(update);
        // 订单保持待使用/待评价，用户评价后再置已完成
    }

    @Override
    public ConsultChatPageVo chatList(Long userId, Long consultId, Integer page, Integer limit) {
        Consultation consultation = requireChatParticipant(userId, consultId);
        iConsultChatService.markConsultRead(userId, consultation.getId());
        long pageNum = page == null || page < 1 ? 1L : page.longValue();
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<ConsultChat> p = new Page<>(pageNum, size);
        Page<ConsultChat> result = iConsultChatService.page(p, new QueryWrapper<ConsultChat>().lambda()
                .eq(ConsultChat::getConsultId, consultation.getId())
                .orderByAsc(ConsultChat::getCreateTime));
        Map<Long, String> avatarMap = buildSenderAvatarMap(consultation, result.getRecords());
        List<ConsultChatVo> list = result.getRecords().stream()
                .map(m -> toChatVo(m, userId, avatarMap))
                .collect(Collectors.toList());
        boolean canCommunicate = ConsultCommunicateHelper.canCommunicate(
                consultation.getStatus(), consultation.getCompleteTime());
        ConsultChatPageVo pageVo = new ConsultChatPageVo();
        pageVo.setCanCommunicate(canCommunicate);
        pageVo.setCommunicateTip(canCommunicate ? null : ConsultCommunicateHelper.closedTip());
        pageVo.setList(list);
        pageVo.setTotal(result.getTotal());
        pageVo.setPage(pageNum);
        pageVo.setLimit(size);
        return pageVo;
    }

    @Override
    public void chatMarkRead(Long userId, Long consultId) {
        Consultation consultation = requireChatParticipant(userId, consultId);
        iConsultChatService.markConsultRead(userId, consultation.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void chatSend(Long userId, ConsultChatSendBo bo) {
        Consultation consultation = requireChatParticipant(userId, bo.getConsultId());
        if (!ConsultCommunicateHelper.canCommunicate(consultation.getStatus(), consultation.getCompleteTime())) {
            if (!Objects.equals(consultation.getStatus(), CONSULT_STATUS_BOOKED)
                    && !Objects.equals(consultation.getStatus(), CONSULT_STATUS_DONE)) {
                throw new BizException("该问诊暂不可聊天");
            }
            throw new BizException(ConsultCommunicateHelper.closedTip());
        }
        Long doctorUserId = resolveDoctorUserId(consultation.getBookDoctorId());
        if (doctorUserId == null) {
            throw new BizException("医生账号未绑定，暂无法聊天");
        }
        Long patientUserId = consultation.getUserId();
        Long receiverId;
        if (Objects.equals(userId, doctorUserId)) {
            receiverId = patientUserId;
        } else if (Objects.equals(userId, patientUserId)) {
            receiverId = doctorUserId;
        } else {
            throw new BizException("无权发送消息");
        }

        int messageType = bo.getMessageType() == null ? 1 : bo.getMessageType();
        if (messageType != 1 && messageType != 2 && messageType != 3 && messageType != 4) {
            throw new BizException("不支持的消息类型");
        }
        String content = StringUtils.trimToEmpty(bo.getContent());
        if (StringUtils.isBlank(content)) {
            throw new BizException(messageType == 1 ? "消息内容不能为空" : "请先上传文件");
        }
        if (content.length() > 2000) {
            throw new BizException("消息过长");
        }

        UserEntity sender = iUserService.getById(userId);
        UserEntity receiver = iUserService.getById(receiverId);
        ConsultChat chat = new ConsultChat();
        chat.setChatCode("CC" + GenUtil.genOrderNo());
        chat.setConsultId(consultation.getId());
        chat.setConsultCode(consultation.getConsultCode());
        chat.setSenderUserId(userId);
        chat.setSenderName(displayName(sender));
        chat.setReceiverUserId(receiverId);
        chat.setReceiverName(displayName(receiver));
        chat.setContent(content);
        chat.setMessageType(messageType);
        chat.setReadStatus(0);
        iConsultChatService.save(chat);
        Map<Long, String> avatarMap = buildSenderAvatarMap(consultation,
                java.util.Collections.singletonList(chat));
        ConsultChatVo pushVo = toChatVo(chat, receiverId, avatarMap);
        // 仅 WebSocket 实时推送，不落站内消息
        consultChatWebSocketPushService.pushNewMessage(receiverId, pushVo);
    }

    private Consultation requireChatParticipant(Long userId, Long consultId) {
        Consultation consultation = iConsultationService.getById(consultId);
        if (consultation == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Long doctorUserId = resolveDoctorUserId(consultation.getBookDoctorId());
        boolean isPatient = Objects.equals(userId, consultation.getUserId());
        boolean isDoctor = doctorUserId != null && Objects.equals(userId, doctorUserId);
        if (!isPatient && !isDoctor) {
            throw new BizException("无权查看该会话");
        }
        return consultation;
    }

    private Long resolveDoctorUserId(Long doctorId) {
        if (doctorId == null) {
            return null;
        }
        Doctor doctor = iDoctorService.getById(doctorId);
        return doctor == null ? null : doctor.getUserId();
    }

    private ConsultChatVo toChatVo(ConsultChat m, Long userId, Map<Long, String> avatarMap) {
        ConsultChatVo vo = new ConsultChatVo();
        vo.setChatCode(m.getChatCode());
        vo.setConsultId(m.getConsultId());
        vo.setSenderName(m.getSenderName());
        vo.setSenderAvatar(avatarMap == null ? null : avatarMap.get(m.getSenderUserId()));
        vo.setIsSelf(Objects.equals(m.getSenderUserId(), userId));
        vo.setContent(m.getContent());
        vo.setMessageType(m.getMessageType());
        vo.setCreateTime(m.getCreateTime());
        return vo;
    }

    /** 发送者头像：医生优先用医生档案头像，否则用用户头像 */
    private Map<Long, String> buildSenderAvatarMap(Consultation consultation, List<ConsultChat> messages) {
        Map<Long, String> avatarMap = new java.util.HashMap<>();
        if (messages == null || messages.isEmpty()) {
            return avatarMap;
        }
        Set<Long> senderIds = messages.stream()
                .map(ConsultChat::getSenderUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (senderIds.isEmpty()) {
            return avatarMap;
        }
        Map<Long, UserEntity> userMap = iUserService.listByIds(senderIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        Doctor doctor = consultation.getBookDoctorId() == null ? null
                : iDoctorService.getById(consultation.getBookDoctorId());
        for (Long senderId : senderIds) {
            String avatar = null;
            if (doctor != null && Objects.equals(doctor.getUserId(), senderId)
                    && StringUtils.isNotBlank(doctor.getAvatar())) {
                avatar = doctor.getAvatar();
            } else {
                UserEntity user = userMap.get(senderId);
                if (user != null && StringUtils.isNotBlank(user.getAvatar())) {
                    avatar = user.getAvatar();
                }
            }
            if (StringUtils.isNotBlank(avatar)) {
                avatarMap.put(senderId, avatar);
            }
        }
        return avatarMap;
    }

    private String displayName(UserEntity user) {
        if (user == null) {
            return "";
        }
        return StringUtils.defaultIfBlank(user.getRealName(),
                StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
    }

    private UserEntity requireUser(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        return user;
    }

    private void requireDoctor(Long userId) {
        UserEntity user = requireUser(userId);
        if (!Objects.equals(user.getIsDoctor(), 1)) {
            throw new BizException("非医生账号");
        }
    }

    private void requireStaff(Long userId) {
        UserEntity user = requireUser(userId);
        if (!Objects.equals(user.getIsServiceStaff(), 1)) {
            throw new BizException("非上门员账号");
        }
    }

    private Doctor requireLinkedDoctor(Long userId) {
        Doctor doctor = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getUserId, userId)
                .last("LIMIT 1"));
        if (doctor == null) {
            throw new BizException("医生档案未绑定，请联系管理员");
        }
        return doctor;
    }

    private ServiceBooking requireStaffBooking(Long userId, Long bookingId) {
        ServiceBooking booking = iServiceBookingService.getById(bookingId);
        if (booking == null) {
            throw new BizException("工单不存在");
        }
        if (!Objects.equals(booking.getStaffUserId(), userId)) {
            throw new BizException("无权操作该工单");
        }
        return booking;
    }
}
