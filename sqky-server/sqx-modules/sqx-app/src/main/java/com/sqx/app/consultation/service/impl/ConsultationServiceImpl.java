package com.sqx.app.consultation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.enums.UserStatus;
import com.sqx.app.base.user.enums.UserType;
import com.sqx.app.consultation.ai.ConsultationAiClient;
import com.sqx.app.consultation.ai.ConsultationAiResult;
import com.sqx.app.consultation.ai.ConsultationChatGreeting;
import com.sqx.app.consultation.ai.DoctorSlotTemplate;
import com.sqx.app.consultation.db.service.*;
import com.sqx.app.consultation.domain.bo.*;
import com.sqx.app.consultation.domain.entity.*;
import com.sqx.app.consultation.domain.vo.*;
import com.sqx.app.consultation.service.ConsultationService;
import com.sqx.app.consultation.support.ConsultCommunicateHelper;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.db.service.IMallOrderService;
import com.sqx.app.mallcommerce.db.service.IOrderItemService;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;
import com.sqx.app.mallcommerce.domain.entity.OrderItem;
import com.sqx.app.mallcommerce.enums.OrderStatus;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ConsultationServiceImpl implements ConsultationService {

    private static final int STATUS_ENABLED = 1;
    private static final int STATUS_DIAGNOSED = 2;
    private static final int STATUS_BOOKED = 3;
    private static final int STATUS_DONE = 4;
    private static final int STATUS_PENDING_PAY = 5;
    private static final int STATUS_CANCELLED = 6;
    private static final int PAY_STATUS_NONE = 0;
    private static final int PAY_STATUS_PENDING = 1;
    private static final int PAY_STATUS_PAID = 2;
    private static final int PAY_STATUS_CANCELLED = 3;
    private static final int SETTLE_STATUS_NONE = 0;
    private static final int SETTLE_STATUS_WITHDRAWABLE = 1;
    private static final String CONFIG_DEFAULT_FEE = "biz_consultation_default_fee";
    /** 临时关闭问诊收费；恢复时读取系统配置 biz_consultation_pay_enabled（是/否） */
    @SuppressWarnings("unused")
    private static final String CONFIG_PAY_ENABLED = "biz_consultation_pay_enabled";
    private static final String CONFIG_DOCTOR_COMMISSION_RATE = "biz_consultation_doctor_commission_rate";
    private static final BigDecimal DEFAULT_DOCTOR_COMMISSION_RATE = new BigDecimal("0.80");

    private static final int SCHEDULE_AVAILABLE = 1;
    private static final int SCHEDULE_FULL = 2;
    private static final int LEAVE_TYPE_DAY = 1;
    private static final int LEAVE_TYPE_SLOT = 2;
    private static final int LEAVE_STATUS_ACTIVE = 1;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private ISymptomTagService iSymptomTagService;
    @Resource
    private IDrugService iDrugService;
    @Resource
    private IDoctorService iDoctorService;
    @Resource
    private IDoctorScheduleService iDoctorScheduleService;
    @Resource
    private IDoctorLeaveService iDoctorLeaveService;
    @Resource
    private IConsultationService iConsultationService;
    @Resource
    private IConsultationDrugService iConsultationDrugService;
    @Resource
    private IConsultationAiConfigService iConsultationAiConfigService;
    @Resource
    private ConsultationAiClient consultationAiClient;
    @Resource
    private NotificationTemplateService notificationTemplateService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IConsultChatService iConsultChatService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IOrderItemService iOrderItemService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;

    @Override
    public List<SymptomTagVo> listEnabledTags() {
        List<SymptomTag> list = iSymptomTagService.list(new QueryWrapper<SymptomTag>().lambda()
                .eq(SymptomTag::getStatus, STATUS_ENABLED)
                .orderByAsc(SymptomTag::getSortOrder)
                .orderByAsc(SymptomTag::getId));
        return list.stream().map(this::toTagVo).collect(Collectors.toList());
    }

    @Override
    public ConsultationAiBootstrapVo aiBootstrap() {
        Map<String, String> configMap = loadAiConfigMap();
        ConsultationAiBootstrapVo vo = new ConsultationAiBootstrapVo();
        vo.setEnabled(!"false".equalsIgnoreCase(configMap.getOrDefault("ai_enabled", "true")));
        vo.setGreeting(StringUtils.defaultIfBlank(
                configMap.get("default_greeting"),
                "您好，我是AI健康助手。请描述您的症状，我会为您提供初步健康建议。"));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConsultationSubmitVo submit(Long userId, ConsultationSubmitBo bo) {
        Map<String, String> configMap = loadAiConfigMap();
        ConsultationAiResult aiResult = consultationAiClient.analyze(bo.getDescription(), configMap);

        Consultation entity = new Consultation();
        entity.setConsultCode("CS" + GenUtil.genOrderNo());
        entity.setUserId(userId);
        entity.setDescription(bo.getDescription());
        entity.setSymptomSummary(truncate(bo.getDescription(), 120));
        entity.setStatus(STATUS_DIAGNOSED);
        entity.setConclusion(aiResult.getConclusion());
        entity.setReliability(aiResult.getReliability() != null ? aiResult.getReliability() : 80);
        entity.setAnalysis(StringUtils.defaultIfBlank(aiResult.getAnalysis(),
                "<p>已根据您的症状完成初步分析，请结合健康建议观察变化。</p>"));
        entity.setRiskLevel(StringUtils.defaultIfBlank(aiResult.getRiskLevel(), "low"));
        entity.setAdvice(StringUtils.defaultIfBlank(aiResult.getAdvice(),
                "保持规律作息，如症状加重请及时就医或预约社区医生。"));
        iConsultationService.save(entity);

        saveRecommendedDrugs(entity.getId(), aiResult.getDrugCodes());

        notificationTemplateService.sendConsultationResult(userId, entity.getId(), entity.getConclusion());

        ConsultationSubmitVo vo = new ConsultationSubmitVo();
        vo.setId(entity.getId());
        vo.setConsultCode(entity.getConsultCode());
        return vo;
    }

    @Override
    public AppPageVo<ConsultationHistoryVo> history(Long userId, Integer page, Integer limit) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<Consultation> p = new Page<>(pageNum, size);
        QueryWrapper<Consultation> qw = new QueryWrapper<>();
        qw.lambda().eq(Consultation::getUserId, userId).orderByDesc(Consultation::getCreateTime);
        IPage<Consultation> entityPage = iConsultationService.page(p, qw);
        List<ConsultationHistoryVo> list = entityPage.getRecords().stream()
                .map(this::toHistoryVo).collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), (long) pageNum, size);
    }

    @Override
    public ConsultationDetailVo detail(Long userId, Long id) {
        Consultation entity = getUserConsultation(userId, id);
        return toDetailVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConsultationChatVo chat(Long userId, ConsultationChatBo bo) {
        Map<String, String> configMap = loadAiConfigMap();
        String reply = consultationAiClient.chat(bo.getMessage(), bo.getHistory(), configMap);
        ConsultationChatVo vo = new ConsultationChatVo();
        vo.setReply(reply);

        Long consultId = persistChatAsHistory(userId, bo, reply, configMap);
        if (consultId != null) {
            vo.setConsultId(consultId);
        }
        return vo;
    }

    /**
     * 聊天页也会写入「历史问诊记录」：症状类对话建档/更新；纯打招呼不落库。
     */
    private Long persistChatAsHistory(Long userId, ConsultationChatBo bo, String reply, Map<String, String> configMap) {
        String message = StringUtils.trimToEmpty(bo.getMessage());
        if (!shouldPersistChatMessage(message, reply)) {
            return bo.getConsultId();
        }
        if (bo.getConsultId() != null) {
            Consultation existing = getUserConsultation(userId, bo.getConsultId());
            Consultation update = new Consultation();
            update.setId(existing.getId());
            String mergedDesc = StringUtils.defaultString(existing.getDescription());
            if (!mergedDesc.contains(message)) {
                mergedDesc = StringUtils.isBlank(mergedDesc) ? message : mergedDesc + "；" + message;
            }
            update.setDescription(mergedDesc);
            update.setSymptomSummary(truncate(mergedDesc, 120));
            update.setConclusion(truncate(reply, 200));
            update.setAnalysis(reply);
            update.setAdvice("以上为AI初步参考，如症状加重请预约社区医生。");
            if (containsHighRisk(message + reply, configMap)) {
                update.setRiskLevel("high");
                update.setReliability(60);
            } else {
                update.setRiskLevel(StringUtils.defaultIfBlank(existing.getRiskLevel(), "low"));
            }
            iConsultationService.updateById(update);
            return existing.getId();
        }

        Consultation entity = new Consultation();
        entity.setConsultCode("CS" + GenUtil.genOrderNo());
        entity.setUserId(userId);
        entity.setDescription(message);
        entity.setSymptomSummary(truncate(message, 120));
        entity.setStatus(STATUS_DIAGNOSED);
        entity.setConclusion(truncate(reply, 200));
        entity.setAnalysis(reply);
        entity.setAdvice("以上为AI初步参考，如症状加重请预约社区医生。");
        entity.setReliability(parseReliability(configMap.get("reliability_base"), 80));
        entity.setRiskLevel(containsHighRisk(message + reply, configMap) ? "high" : "low");
        iConsultationService.save(entity);
        return entity.getId();
    }

    private boolean shouldPersistChatMessage(String message, String reply) {
        if (StringUtils.isBlank(message) || StringUtils.isBlank(reply)) {
            return false;
        }
        if (reply.contains("AI 服务暂时不可用") || reply.contains("AI 暂时没有生成有效回复")) {
            return false;
        }
        String t = message.replaceAll("[\\s　，。！？!?~～、]+", "");
        if (ConsultationChatGreeting.isGreeting(message)) {
            return false;
        }
        // 本地秒回的引导话术也不建档
        if (reply.contains("请直接描述哪里不舒服")) {
            return false;
        }
        return t.length() >= 2;
    }

    private boolean containsHighRisk(String text, Map<String, String> configMap) {
        String high = configMap.getOrDefault("risk_high_keywords", "胸痛,呼吸困难,昏迷,大出血");
        if (StringUtils.isBlank(text) || StringUtils.isBlank(high)) {
            return false;
        }
        for (String kw : high.split(",")) {
            if (StringUtils.isNotBlank(kw) && text.contains(kw.trim())) {
                return true;
            }
        }
        return false;
    }

    private int parseReliability(String val, int defaultVal) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    @Override
    public List<DoctorVo> listDoctorsWithSlots(String date, Long communityId) {
        if (communityId == null) {
            return Collections.emptyList();
        }
        LocalDate slotDate = parseBookDate(date);
        List<Doctor> doctors = iDoctorService.list(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getStatus, STATUS_ENABLED)
                .eq(Doctor::getCommunityId, communityId)
                .orderByAsc(Doctor::getId));
        if (doctors.isEmpty()) {
            return Collections.emptyList();
        }

        LocalDateTime dayStart = slotDate.atStartOfDay();
        LocalDateTime dayEnd = slotDate.plusDays(1).atStartOfDay();
        List<Long> doctorIds = doctors.stream().map(Doctor::getId).collect(Collectors.toList());
        // 当天已预约记录（按 book_time 落在该日）
        List<Consultation> booked = iConsultationService.list(new QueryWrapper<Consultation>().lambda()
                .in(Consultation::getBookDoctorId, doctorIds)
                .in(Consultation::getStatus, STATUS_BOOKED, STATUS_DONE)
                .ge(Consultation::getBookTime, dayStart)
                .lt(Consultation::getBookTime, dayEnd));
        Map<Long, Set<LocalTime>> bookedStarts = new HashMap<>();
        for (Consultation c : booked) {
            if (c.getBookDoctorId() == null || c.getBookTime() == null) {
                continue;
            }
            bookedStarts
                    .computeIfAbsent(c.getBookDoctorId(), k -> new HashSet<>())
                    .add(c.getBookTime().toLocalTime().withMinute(0).withSecond(0).withNano(0));
        }

        // 当天休息/停诊
        List<DoctorLeave> leaves = iDoctorLeaveService.list(new QueryWrapper<DoctorLeave>().lambda()
                .in(DoctorLeave::getDoctorId, doctorIds)
                .eq(DoctorLeave::getLeaveDate, slotDate)
                .eq(DoctorLeave::getStatus, LEAVE_STATUS_ACTIVE));
        Map<Long, List<DoctorLeave>> leaveMap = leaves.stream()
                .collect(Collectors.groupingBy(DoctorLeave::getDoctorId));

        LocalDateTime now = LocalDateTime.now();
        List<DoctorSlotTemplate.SlotDef> template = DoctorSlotTemplate.allDaySlots();
        String dateStr = slotDate.format(DATE_FMT);

        return doctors.stream().map(d -> {
            DoctorVo vo = toDoctorVo(d);
            List<DoctorLeave> doctorLeaves = leaveMap.getOrDefault(d.getId(), Collections.emptyList());
            boolean restDay = doctorLeaves.stream().anyMatch(l -> Objects.equals(l.getLeaveType(), LEAVE_TYPE_DAY));
            String restReason = doctorLeaves.stream()
                    .filter(l -> Objects.equals(l.getLeaveType(), LEAVE_TYPE_DAY))
                    .map(DoctorLeave::getReason)
                    .filter(StringUtils::isNotBlank)
                    .findFirst()
                    .orElse(restDay ? "休息/停诊" : null);
            Set<String> restSlotRanges = doctorLeaves.stream()
                    .filter(l -> Objects.equals(l.getLeaveType(), LEAVE_TYPE_SLOT))
                    .map(DoctorLeave::getSlotCode)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.toSet());
            vo.setRestDay(restDay);
            vo.setRestReason(restReason);

            Set<LocalTime> taken = bookedStarts.getOrDefault(d.getId(), Collections.emptySet());
            List<DoctorSlotVo> slots = new ArrayList<>();
            for (DoctorSlotTemplate.SlotDef def : template) {
                DoctorSlotVo slot = new DoctorSlotVo();
                slot.setCode(def.getCode());
                slot.setDate(dateStr);
                slot.setTime(def.getLabel());
                boolean past = slotDate.isEqual(LocalDate.now())
                        && !LocalDateTime.of(slotDate, def.getEnd()).isAfter(now);
                boolean rest = restDay || restSlotRanges.stream()
                        .anyMatch(range -> leaveRangeOverlaps(range, def.getStart(), def.getEnd()));
                boolean occupied = taken.contains(def.getStart());
                slot.setRest(rest);
                slot.setFull(past || rest || occupied);
                slots.add(slot);
            }
            vo.setSlots(slots);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConsultationBookVo book(Long userId, ConsultationBookBo bo) {
        Doctor doctor = iDoctorService.getById(bo.getDoctorId());
        if (doctor == null || !Objects.equals(doctor.getStatus(), STATUS_ENABLED)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        LocalDate slotDate = parseBookDate(bo.getDate());
        DoctorSlotTemplate.SlotDef slotDef = resolveSlotDef(bo.getStartTime());
        LocalDateTime slotStart = LocalDateTime.of(slotDate, slotDef.getStart());
        LocalDateTime slotEnd = LocalDateTime.of(slotDate, slotDef.getEnd());
        if (!slotEnd.isAfter(LocalDateTime.now())) {
            throw new BizException("该时段已过期，请选择其他时间");
        }
        assertDoctorNotOnLeave(doctor.getId(), slotDate, slotDef.getCode());
        long conflict = iConsultationService.count(new QueryWrapper<Consultation>().lambda()
                .eq(Consultation::getBookDoctorId, doctor.getId())
                .in(Consultation::getStatus, STATUS_BOOKED, STATUS_DONE, STATUS_PENDING_PAY)
                .ge(Consultation::getBookTime, slotStart)
                .lt(Consultation::getBookTime, slotEnd));
        if (conflict > 0) {
            throw new BizException("该时段已被预约，请换一个时间");
        }

        String slotLabel = slotDate.format(DATE_FMT) + " " + slotDef.getLabel();
        // 先看全平台支付开关，再看医生挂号费（0=免费；>0=走支付+后续分佣）
        BigDecimal fee = resolveConsultFee(doctor);
        boolean needPay = fee.compareTo(BigDecimal.ZERO) > 0;

        Consultation consultation;
        if (bo.getConsultId() != null) {
            consultation = getUserConsultation(userId, bo.getConsultId());
            consultation.setStatus(needPay ? STATUS_PENDING_PAY : STATUS_BOOKED);
            consultation.setBookDoctorId(doctor.getId());
            consultation.setBookScheduleId(null);
            consultation.setBookTime(slotStart);
            consultation.setPayAmount(fee);
            consultation.setPayStatus(needPay ? PAY_STATUS_PENDING : PAY_STATUS_NONE);
            iConsultationService.updateById(consultation);
            iConsultationService.update(new LambdaUpdateWrapper<Consultation>()
                    .eq(Consultation::getId, consultation.getId())
                    .set(Consultation::getBookScheduleId, null));
        } else {
            consultation = new Consultation();
            consultation.setConsultCode("CS" + GenUtil.genOrderNo());
            consultation.setUserId(userId);
            consultation.setDescription("医生预约");
            consultation.setSymptomSummary("直接预约医生");
            consultation.setStatus(needPay ? STATUS_PENDING_PAY : STATUS_BOOKED);
            consultation.setBookDoctorId(doctor.getId());
            consultation.setBookScheduleId(null);
            consultation.setBookTime(slotStart);
            consultation.setPayAmount(fee);
            consultation.setPayStatus(needPay ? PAY_STATUS_PENDING : PAY_STATUS_NONE);
            iConsultationService.save(consultation);
        }

        ConsultationBookVo vo = new ConsultationBookVo();
        vo.setConsultId(consultation.getId());
        vo.setDoctorName(doctor.getName());
        vo.setSlotTime(slotLabel);
        vo.setPayAmount(fee);
        vo.setNeedPay(needPay);

        if (needPay) {
            String orderNo = createConsultationOrder(userId, consultation, doctor, fee, slotLabel);
            consultation.setOrderNo(orderNo);
            iConsultationService.update(new LambdaUpdateWrapper<Consultation>()
                    .eq(Consultation::getId, consultation.getId())
                    .set(Consultation::getOrderNo, orderNo));
            vo.setOrderId(orderNo);
        } else {
            notificationTemplateService.sendConsultationBooked(userId,
                    consultation.getId(), doctor.getName(), slotLabel);
        }
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onPaymentSuccess(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            return;
        }
        Consultation consultation = iConsultationService.getOne(new QueryWrapper<Consultation>().lambda()
                .eq(Consultation::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (consultation == null) {
            return;
        }
        if (!Objects.equals(consultation.getStatus(), STATUS_PENDING_PAY)
                && !Objects.equals(consultation.getPayStatus(), PAY_STATUS_PENDING)) {
            return;
        }
        Consultation update = new Consultation();
        update.setId(consultation.getId());
        update.setStatus(STATUS_BOOKED);
        update.setPayStatus(PAY_STATUS_PAID);
        iConsultationService.updateById(update);

        Doctor doctor = consultation.getBookDoctorId() == null ? null
                : iDoctorService.getById(consultation.getBookDoctorId());
        String doctorName = doctor != null ? doctor.getName() : "医生";
        String slotLabel = formatBookSlotLabel(consultation.getBookTime());
        notificationTemplateService.sendConsultationBooked(consultation.getUserId(),
                consultation.getId(), doctorName, slotLabel);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void onOrderCancelled(String orderNo) {
        if (StringUtils.isBlank(orderNo)) {
            return;
        }
        Consultation consultation = iConsultationService.getOne(new QueryWrapper<Consultation>().lambda()
                .eq(Consultation::getOrderNo, orderNo)
                .last("LIMIT 1"));
        if (consultation == null || !Objects.equals(consultation.getStatus(), STATUS_PENDING_PAY)) {
            return;
        }
        Consultation update = new Consultation();
        update.setId(consultation.getId());
        update.setStatus(STATUS_CANCELLED);
        update.setPayStatus(PAY_STATUS_CANCELLED);
        iConsultationService.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void settleDoctorIncomeOnComplete(Long consultId) {
        if (consultId == null) {
            return;
        }
        Consultation consultation = iConsultationService.getById(consultId);
        if (consultation == null) {
            return;
        }
        // 幂等：已可提现，或已写过结算记录（含免费记一笔）
        if (consultation.getSettleStatus() != null && consultation.getSettleStatus() >= SETTLE_STATUS_WITHDRAWABLE) {
            return;
        }
        if (consultation.getSettleTime() != null) {
            return;
        }
        // 免费 / 未付费：不分佣，仅落结算记录
        BigDecimal payAmount = consultation.getPayAmount() == null ? BigDecimal.ZERO : consultation.getPayAmount();
        if (!Objects.equals(consultation.getPayStatus(), PAY_STATUS_PAID) || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            Consultation skip = new Consultation();
            skip.setId(consultation.getId());
            skip.setSettleStatus(SETTLE_STATUS_NONE);
            skip.setCommissionRate(BigDecimal.ZERO);
            skip.setDoctorAmount(BigDecimal.ZERO);
            skip.setPlatformAmount(BigDecimal.ZERO);
            skip.setSettleTime(LocalDateTime.now());
            iConsultationService.updateById(skip);
            return;
        }

        Doctor doctor = consultation.getBookDoctorId() == null ? null
                : iDoctorService.getById(consultation.getBookDoctorId());
        if (doctor == null || doctor.getUserId() == null) {
            throw new BizException("医生账号未绑定，无法结算收益");
        }

        BigDecimal rate = resolveDoctorCommissionRate(doctor);
        BigDecimal doctorAmount = payAmount.multiply(rate).setScale(2, java.math.RoundingMode.HALF_UP);
        if (doctorAmount.compareTo(payAmount) > 0) {
            doctorAmount = payAmount;
        }
        BigDecimal platformAmount = payAmount.subtract(doctorAmount).setScale(2, java.math.RoundingMode.HALF_UP);

        Long orderId = null;
        if (StringUtils.isNotBlank(consultation.getOrderNo())) {
            MallOrder order = iMallOrderService.getOne(new QueryWrapper<MallOrder>().lambda()
                    .eq(MallOrder::getOrderNo, consultation.getOrderNo())
                    .last("LIMIT 1"));
            if (order != null) {
                orderId = order.getId();
            }
        }

        LocalDateTime now = LocalDateTime.now();
        if (doctorAmount.compareTo(BigDecimal.ZERO) > 0) {
            String title = "问诊收益";
            String description = "问诊单 " + StringUtils.defaultString(consultation.getConsultCode())
                    + " 完成入账";
            iReferralUserCommissionService.incrDoctorConsult(
                    orderId, doctor.getUserId(), rate, doctorAmount, title, description);
        }

        Consultation update = new Consultation();
        update.setId(consultation.getId());
        update.setCommissionRate(rate);
        update.setDoctorAmount(doctorAmount);
        update.setPlatformAmount(platformAmount);
        update.setSettleStatus(SETTLE_STATUS_WITHDRAWABLE);
        update.setSettleTime(now);
        iConsultationService.updateById(update);
    }

    private BigDecimal resolveDoctorCommissionRate(Doctor doctor) {
        if (doctor != null && doctor.getCommissionRate() != null) {
            return normalizeCommissionRate(doctor.getCommissionRate());
        }
        String raw = ConfigUtil.getConfigValueOrDefault(CONFIG_DOCTOR_COMMISSION_RATE);
        if (StringUtils.isBlank(raw)) {
            return DEFAULT_DOCTOR_COMMISSION_RATE;
        }
        try {
            return normalizeCommissionRate(new BigDecimal(raw.trim()));
        } catch (Exception e) {
            return DEFAULT_DOCTOR_COMMISSION_RATE;
        }
    }

    private BigDecimal normalizeCommissionRate(BigDecimal rate) {
        if (rate == null) {
            return DEFAULT_DOCTOR_COMMISSION_RATE;
        }
        if (rate.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (rate.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return rate.setScale(4, java.math.RoundingMode.HALF_UP);
    }

    private String createConsultationOrder(Long userId, Consultation consultation, Doctor doctor,
                                           BigDecimal fee, String slotLabel) {
        String orderNo = GenUtil.genOrderNo();
        MallOrder order = new MallOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType("consultation");
        order.setBusinessType("consultation");
        order.setStatus(OrderStatus.PENDING_PAY.getCode());
        order.setGoodsAmount(fee);
        order.setShippingAmount(BigDecimal.ZERO);
        order.setCouponAmount(BigDecimal.ZERO);
        order.setTotalAmount(fee);
        order.setPayAmount(fee);
        order.setPayMethod("wxpay");
        order.setRemark("医生预约-" + doctor.getName() + "-" + slotLabel);
        iMallOrderService.save(order);

        OrderItem orderItem = new OrderItem();
        orderItem.setOrderId(order.getId());
        orderItem.setOrderNo(orderNo);
        orderItem.setProductId(doctor.getId());
        orderItem.setProductCode(doctor.getDoctorCode());
        orderItem.setProductName("挂号费-" + doctor.getName());
        orderItem.setProductImage(doctor.getAvatar());
        orderItem.setSpecLabel(slotLabel);
        orderItem.setPrice(fee);
        orderItem.setQuantity(1);
        orderItem.setSubtotal(fee);
        iOrderItemService.save(orderItem);
        return orderNo;
    }

    /**
     * 下单计费：
     * 1) biz_consultation_pay_enabled=否 → 全平台免费；
     * 2) 开启支付时看医生挂号费：0=免费，>0=需支付；医生未设置则取 biz_consultation_default_fee。
     */
    private BigDecimal resolveConsultFee(Doctor doctor) {
        if (!isConsultationPayEnabled()) {
            return BigDecimal.ZERO;
        }
        if (doctor != null && doctor.getConsultFee() != null) {
            return doctor.getConsultFee().max(BigDecimal.ZERO);
        }
        return resolveDefaultConsultFeeFromConfig();
    }

    /** 系统配置 biz_consultation_default_fee；解析失败或空视为 0 */
    private BigDecimal resolveDefaultConsultFeeFromConfig() {
        String raw = ConfigUtil.getConfigValueOrDefault(CONFIG_DEFAULT_FEE);
        if (StringUtils.isBlank(raw)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim()).max(BigDecimal.ZERO);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /** 系统配置 biz_consultation_pay_enabled：是/否；当前临时一律关闭问诊收费 */
    private boolean isConsultationPayEnabled() {
        return false;
    }

    private void assertDoctorNotOnLeave(Long doctorId, LocalDate date, String slotCode) {
        DoctorSlotTemplate.SlotDef bookSlot = resolveSlotDef(slotCode);
        List<DoctorLeave> leaves = iDoctorLeaveService.list(new QueryWrapper<DoctorLeave>().lambda()
                .eq(DoctorLeave::getDoctorId, doctorId)
                .eq(DoctorLeave::getLeaveDate, date)
                .eq(DoctorLeave::getStatus, LEAVE_STATUS_ACTIVE));
        for (DoctorLeave leave : leaves) {
            if (Objects.equals(leave.getLeaveType(), LEAVE_TYPE_DAY)) {
                throw new BizException(StringUtils.defaultIfBlank(leave.getReason(), "医生当日休息/停诊，暂不可预约"));
            }
            if (Objects.equals(leave.getLeaveType(), LEAVE_TYPE_SLOT)
                    && leaveRangeOverlaps(leave.getSlotCode(), bookSlot.getStart(), bookSlot.getEnd())) {
                throw new BizException(StringUtils.defaultIfBlank(leave.getReason(), "医生该时段休息，请换其他时间"));
            }
        }
    }

    private LocalDate parseBookDate(String date) {
        if (StringUtils.isBlank(date)) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(date.trim(), DATE_FMT);
        } catch (Exception e) {
            throw new BizException("预约日期格式错误");
        }
    }

    private DoctorSlotTemplate.SlotDef resolveSlotDef(String startTime) {
        String code = StringUtils.trimToEmpty(startTime);
        if (code.length() >= 5) {
            code = code.substring(0, 5);
        }
        for (DoctorSlotTemplate.SlotDef def : DoctorSlotTemplate.allDaySlots()) {
            if (def.getCode().equals(code)) {
                return def;
            }
        }
        throw new BizException("无效的预约时段");
    }

    @Override
    public AppPageVo<ConsultationAppointmentVo> myAppointments(Long userId, Integer page, Integer limit) {
        long current = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<Consultation> pg = new Page<>(current, size);
        IPage<Consultation> result = iConsultationService.page(pg, new QueryWrapper<Consultation>().lambda()
                .eq(Consultation::getUserId, userId)
                .isNotNull(Consultation::getBookDoctorId)
                .orderByDesc(Consultation::getBookTime)
                .orderByDesc(Consultation::getId));

        Set<Long> doctorIds = result.getRecords().stream()
                .map(Consultation::getBookDoctorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> scheduleIds = result.getRecords().stream()
                .map(Consultation::getBookScheduleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Doctor> doctorMap = doctorIds.isEmpty() ? Collections.emptyMap()
                : iDoctorService.listByIds(doctorIds).stream()
                .collect(Collectors.toMap(Doctor::getId, d -> d, (a, b) -> a));
        Set<Long> doctorUserIds = doctorMap.values().stream()
                .map(Doctor::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, UserEntity> doctorUserMap = doctorUserIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(doctorUserIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        Map<Long, DoctorSchedule> scheduleMap = scheduleIds.isEmpty() ? Collections.emptyMap()
                : iDoctorScheduleService.listByIds(scheduleIds).stream()
                .collect(Collectors.toMap(DoctorSchedule::getId, s -> s, (a, b) -> a));

        List<Long> consultIds = result.getRecords().stream().map(Consultation::getId).collect(Collectors.toList());
        Map<Long, Integer> unreadMap = iConsultChatService.countUnreadByConsultIds(userId, consultIds);

        List<ConsultationAppointmentVo> list = result.getRecords().stream().map(c -> {
            ConsultationAppointmentVo vo = new ConsultationAppointmentVo();
            vo.setId(c.getId());
            vo.setConsultCode(c.getConsultCode());
            vo.setStatus(c.getStatus());
            if (Objects.equals(c.getStatus(), STATUS_DONE)) {
                vo.setStatusText("已完成");
            } else if (Objects.equals(c.getStatus(), STATUS_PENDING_PAY)) {
                vo.setStatusText("待支付");
            } else if (Objects.equals(c.getStatus(), STATUS_CANCELLED)) {
                vo.setStatusText("已取消");
            } else if (Objects.equals(c.getStatus(), STATUS_BOOKED)) {
                vo.setStatusText("已预约");
            } else {
                vo.setStatusText("已登记");
            }
            vo.setSymptomSummary(c.getSymptomSummary());
            vo.setBookTime(c.getBookTime());
            vo.setPayAmount(c.getPayAmount());
            vo.setPayStatus(c.getPayStatus());
            vo.setOrderNo(c.getOrderNo());
            Doctor doctor = doctorMap.get(c.getBookDoctorId());
            if (doctor != null) {
                vo.setDoctorName(doctor.getName());
                vo.setDoctorTitle(StringUtils.defaultIfBlank(doctor.getTitle(), doctor.getDept()));
                if (doctor.getUserId() != null) {
                    UserEntity doctorUser = doctorUserMap.get(doctor.getUserId());
                    if (doctorUser != null) {
                        vo.setDoctorPhone(doctorUser.getPhone());
                    }
                }
            }
            DoctorSchedule schedule = scheduleMap.get(c.getBookScheduleId());
            if (schedule != null) {
                vo.setSlotLabel(schedule.getSlotLabel());
                if (schedule.getSlotDate() != null) {
                    vo.setSlotDate(schedule.getSlotDate().format(DATE_FMT));
                }
            } else if (c.getBookTime() != null) {
                // 新预约：固定时段模板，直接用 book_time 展示
                vo.setSlotDate(c.getBookTime().toLocalDate().format(DATE_FMT));
                LocalTime t = c.getBookTime().toLocalTime();
                vo.setSlotLabel(String.format("%02d:00-%02d:00", t.getHour(), t.getHour() + 1));
            }
            vo.setUnreadCount(unreadMap.getOrDefault(c.getId(), 0));
            vo.setCanCommunicate(ConsultCommunicateHelper.canCommunicate(c.getStatus(), c.getCompleteTime()));
            return vo;
        }).collect(Collectors.toList());
        return AppPageVo.of(list, result.getTotal(), current, size);
    }

    @Override
    public DrugDetailVo drugDetail(Long drugId) {
        Drug drug = iDrugService.getById(drugId);
        if (drug == null || !Objects.equals(drug.getStatus(), STATUS_ENABLED)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        DrugDetailVo vo = new DrugDetailVo();
        BeanUtils.copyProperties(drug, vo);
        return vo;
    }

    // ========== Admin 症状标签 ==========

    @Override
    public IPage<SymptomTagAdminVo> adminSymptomTagPage(SymptomTagPageBo bo) {
        Page<SymptomTag> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<SymptomTag> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getTagCode()), SymptomTag::getTagCode, bo.getTagCode())
                .like(StringUtils.isNotBlank(bo.getName()), SymptomTag::getName, bo.getName())
                .eq(StringUtils.isNotBlank(bo.getCategory()), SymptomTag::getCategory, bo.getCategory())
                .eq(bo.getStatus() != null, SymptomTag::getStatus, bo.getStatus())
                .orderByAsc(SymptomTag::getSortOrder);
        return iSymptomTagService.page(page, qw).convert(this::toTagAdminVo);
    }

    @Override
    public SymptomTagAdminVo adminSymptomTagInfo(IdBo bo) {
        SymptomTag entity = iSymptomTagService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toTagAdminVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminSymptomTagSave(SymptomTagSaveBo bo) {
        SymptomTag entity = new SymptomTag();
        entity.setTagCode(StringUtils.isNotBlank(bo.getTagCode()) ? bo.getTagCode() : "ST" + GenUtil.genOrderNo());
        entity.setName(bo.getName());
        entity.setCategory(StringUtils.defaultIfBlank(bo.getCategory(), "common"));
        entity.setSortOrder(bo.getSortOrder() != null ? bo.getSortOrder() : 0);
        entity.setStatus(bo.getStatus() != null ? bo.getStatus() : STATUS_ENABLED);
        iSymptomTagService.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminSymptomTagUpdate(SymptomTagSaveBo bo) {
        SymptomTag entity = iSymptomTagService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (StringUtils.isNotBlank(bo.getTagCode())) {
            entity.setTagCode(bo.getTagCode());
        }
        entity.setName(bo.getName());
        entity.setCategory(bo.getCategory());
        if (bo.getSortOrder() != null) {
            entity.setSortOrder(bo.getSortOrder());
        }
        if (bo.getStatus() != null) {
            entity.setStatus(bo.getStatus());
        }
        iSymptomTagService.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminSymptomTagDelete(IdBo bo) {
        iSymptomTagService.removeById(bo.getId());
    }

    // ========== Admin 药品 ==========

    @Override
    public IPage<DrugAdminVo> adminDrugPage(DrugPageBo bo) {
        Page<Drug> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Drug> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getDrugCode()), Drug::getDrugCode, bo.getDrugCode())
                .like(StringUtils.isNotBlank(bo.getName()), Drug::getName, bo.getName())
                .eq(bo.getStatus() != null, Drug::getStatus, bo.getStatus())
                .orderByDesc(Drug::getUpdateTime);
        return iDrugService.page(page, qw).convert(this::toDrugAdminVo);
    }

    @Override
    public DrugAdminVo adminDrugInfo(IdBo bo) {
        Drug entity = iDrugService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toDrugAdminVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDrugSave(DrugSaveBo bo) {
        Drug entity = new Drug();
        entity.setDrugCode(StringUtils.isNotBlank(bo.getDrugCode()) ? bo.getDrugCode() : "DR" + GenUtil.genOrderNo());
        entity.setName(bo.getName());
        entity.setUsage(bo.getUsage());
        entity.setIndication(bo.getIndication());
        entity.setNotes(bo.getNotes());
        entity.setStatus(bo.getStatus() != null ? bo.getStatus() : STATUS_ENABLED);
        iDrugService.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDrugUpdate(DrugSaveBo bo) {
        Drug entity = iDrugService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (StringUtils.isNotBlank(bo.getDrugCode())) {
            entity.setDrugCode(bo.getDrugCode());
        }
        entity.setName(bo.getName());
        entity.setUsage(bo.getUsage());
        entity.setIndication(bo.getIndication());
        entity.setNotes(bo.getNotes());
        if (bo.getStatus() != null) {
            entity.setStatus(bo.getStatus());
        }
        iDrugService.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDrugDelete(IdBo bo) {
        iDrugService.removeById(bo.getId());
    }

    // ========== Admin 问诊记录 ==========

    @Override
    public IPage<ConsultationRecordVo> adminRecordPage(ConsultationRecordPageBo bo) {
        Page<Consultation> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Consultation> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getConsultCode()), Consultation::getConsultCode, bo.getConsultCode())
                .eq(bo.getStatus() != null, Consultation::getStatus, bo.getStatus())
                .eq(StringUtils.isNotBlank(bo.getRiskLevel()), Consultation::getRiskLevel, bo.getRiskLevel())
                .orderByDesc(Consultation::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new QueryWrapper<UserEntity>().lambda()
                    .like(UserEntity::getPhone, bo.getUserPhone()));
            if (users.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(Consultation::getUserId, users.stream().map(UserEntity::getUserId).collect(Collectors.toList()));
        }
        return iConsultationService.page(page, qw).convert(this::toRecordVo);
    }

    @Override
    public ConsultationRecordVo adminRecordInfo(IdBo bo) {
        Consultation entity = iConsultationService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toRecordVo(entity);
    }

    @Override
    public List<ConsultChatAdminVo> adminConsultChatList(IdBo bo) {
        Consultation entity = iConsultationService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        List<ConsultChat> list = iConsultChatService.list(new QueryWrapper<ConsultChat>().lambda()
                .eq(ConsultChat::getConsultId, entity.getId())
                .orderByAsc(ConsultChat::getCreateTime));
        return list.stream().map(chat -> {
            ConsultChatAdminVo vo = new ConsultChatAdminVo();
            vo.setChatCode(chat.getChatCode());
            vo.setConsultId(chat.getConsultId());
            vo.setConsultCode(chat.getConsultCode());
            vo.setSenderUserId(chat.getSenderUserId());
            vo.setSenderName(chat.getSenderName());
            vo.setReceiverUserId(chat.getReceiverUserId());
            vo.setReceiverName(chat.getReceiverName());
            vo.setContent(chat.getContent());
            vo.setMessageType(chat.getMessageType() == null ? 1 : chat.getMessageType());
            vo.setCreateTime(chat.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }

    // ========== Admin AI 参数 ==========

    @Override
    public IPage<ConsultationAiConfigVo> adminAiConfigPage(ConsultationAiConfigPageBo bo) {
        Page<ConsultationAiConfig> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<ConsultationAiConfig> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getConfigKey()), ConsultationAiConfig::getConfigKey, bo.getConfigKey())
                .like(StringUtils.isNotBlank(bo.getConfigName()), ConsultationAiConfig::getConfigName, bo.getConfigName())
                .orderByAsc(ConsultationAiConfig::getConfigKey);
        return iConsultationAiConfigService.page(page, qw).convert(this::toAiConfigVo);
    }

    @Override
    public ConsultationAiConfigVo adminAiConfigInfo(IdBo bo) {
        ConsultationAiConfig entity = iConsultationAiConfigService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toAiConfigVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAiConfigSave(ConsultationAiConfigSaveBo bo) {
        ConsultationAiConfig entity = new ConsultationAiConfig();
        entity.setConfigKey(bo.getConfigKey());
        entity.setConfigName(bo.getConfigName());
        entity.setConfigValue(bo.getConfigValue());
        entity.setRemark(bo.getRemark());
        iConsultationAiConfigService.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAiConfigUpdate(ConsultationAiConfigSaveBo bo) {
        ConsultationAiConfig entity = iConsultationAiConfigService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        entity.setConfigKey(bo.getConfigKey());
        entity.setConfigName(bo.getConfigName());
        entity.setConfigValue(bo.getConfigValue());
        entity.setRemark(bo.getRemark());
        iConsultationAiConfigService.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminAiConfigDelete(IdBo bo) {
        iConsultationAiConfigService.removeById(bo.getId());
    }

    // ========== Admin 医生 ==========

    @Override
    public IPage<DoctorAdminVo> adminDoctorPage(DoctorPageBo bo) {
        Page<Doctor> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Doctor> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getDoctorCode()), Doctor::getDoctorCode, bo.getDoctorCode())
                .like(StringUtils.isNotBlank(bo.getName()), Doctor::getName, bo.getName())
                .like(StringUtils.isNotBlank(bo.getDept()), Doctor::getDept, bo.getDept())
                .eq(bo.getStatus() != null, Doctor::getStatus, bo.getStatus())
                .eq(bo.getCommunityId() != null, Doctor::getCommunityId, bo.getCommunityId())
                .orderByDesc(Doctor::getUpdateTime);
        return iDoctorService.page(page, qw).convert(this::toDoctorAdminVo);
    }

    @Override
    public DoctorAdminVo adminDoctorInfo(IdBo bo) {
        Doctor entity = iDoctorService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toDoctorAdminVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDoctorSave(DoctorSaveBo bo) {
        if (bo.getCommunityId() == null) {
            throw new BizException("所属社区不能为空");
        }
        Long userId = resolveBindUserId(bo);
        assertDoctorUserAvailable(userId, null);
        Doctor entity = new Doctor();
        entity.setDoctorCode(StringUtils.isNotBlank(bo.getDoctorCode()) ? bo.getDoctorCode() : "DC" + GenUtil.genOrderNo());
        entity.setCommunityId(bo.getCommunityId());
        entity.setName(bo.getName());
        entity.setTitle(bo.getTitle());
        entity.setDept(bo.getDept());
        entity.setSpecialty(bo.getSpecialty());
        entity.setAvatar(bo.getAvatar());
        entity.setUserId(userId);
        // 管理端已去掉单医生挂号费/分成，新增时写入系统默认值
        BigDecimal fee = bo.getConsultFee() != null
                ? bo.getConsultFee().max(BigDecimal.ZERO)
                : resolveDefaultConsultFeeFromConfig();
        BigDecimal rate = bo.getCommissionRate() != null
                ? normalizeCommissionRate(bo.getCommissionRate())
                : resolveDoctorCommissionRate(null);
        entity.setConsultFee(fee);
        entity.setCommissionRate(rate);
        entity.setStatus(bo.getStatus() != null ? bo.getStatus() : STATUS_ENABLED);
        iDoctorService.save(entity);
        markUserAsDoctor(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDoctorUpdate(DoctorSaveBo bo) {
        Doctor entity = iDoctorService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Long userId = resolveBindUserId(bo);
        assertDoctorUserAvailable(userId, bo.getId());
        if (StringUtils.isNotBlank(bo.getDoctorCode())) {
            entity.setDoctorCode(bo.getDoctorCode());
        }
        entity.setName(bo.getName());
        entity.setTitle(bo.getTitle());
        entity.setDept(bo.getDept());
        entity.setSpecialty(bo.getSpecialty());
        entity.setAvatar(bo.getAvatar());
        if (bo.getCommunityId() != null) {
            entity.setCommunityId(bo.getCommunityId());
        }
        if (bo.getStatus() != null) {
            entity.setStatus(bo.getStatus());
        }
        iDoctorService.updateById(entity);
        // userId 允许置空；挂号费/分成改由系统全局配置，更新时不覆盖已有值
        iDoctorService.update(new LambdaUpdateWrapper<Doctor>()
                .eq(Doctor::getId, bo.getId())
                .set(Doctor::getUserId, userId));
        markUserAsDoctor(userId);
    }

    /**
     * 绑定账号与员工一致：填手机号则按手机查找，存在则绑定同一人，不存在则新建 App 用户。
     * 未填手机号时兼容旧的 userId；都为空表示不绑定。
     */
    private Long resolveBindUserId(DoctorSaveBo bo) {
        String phone = StringUtils.trimToEmpty(bo.getBindPhone());
        if (StringUtils.isBlank(phone)) {
            return bo.getUserId();
        }
        if (!phone.matches("^1\\d{10}$")) {
            throw new BizException("绑定账号手机号格式不正确");
        }
        UserEntity user = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getPhone, phone)
                .last("LIMIT 1"));
        if (user != null) {
            return user.getUserId();
        }
        String userName = StringUtils.defaultIfBlank(StringUtils.trimToNull(bo.getName()), phone);
        UserEntity created = new UserEntity();
        created.setPhone(phone);
        created.setUserName(userName);
        created.setStatus(UserStatus.ENABLE.getCode());
        created.setUserType(UserType.USER.getCode());
        created.setIsVip(0);
        created.setIsDoctor(1);
        created.setCommunityId(bo.getCommunityId());
        created.setPlatform("admin");
        created.setInvitationCode(GenUtil.genInviteCode(phone));
        iUserService.save(created);
        return created.getUserId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminDoctorDelete(IdBo bo) {
        iDoctorService.removeById(bo.getId());
    }

    /** 同一 App 用户只能绑定一个医生档案 */
    private void assertDoctorUserAvailable(Long userId, Long excludeDoctorId) {
        if (userId == null) {
            return;
        }
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException("绑定用户不存在");
        }
        Doctor occupied = iDoctorService.getOne(new QueryWrapper<Doctor>().lambda()
                .eq(Doctor::getUserId, userId)
                .ne(excludeDoctorId != null, Doctor::getId, excludeDoctorId)
                .last("LIMIT 1"));
        if (occupied != null) {
            throw new BizException("该用户已绑定其他医生档案：" + occupied.getName());
        }
    }

    private void markUserAsDoctor(Long userId) {
        if (userId == null) {
            return;
        }
        iUserService.update(new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, userId)
                .set(UserEntity::getIsDoctor, 1));
    }

    // ========== Admin 排班 ==========

    @Override
    public IPage<DoctorScheduleAdminVo> adminSchedulePage(DoctorSchedulePageBo bo) {
        Page<DoctorSchedule> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<DoctorSchedule> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getScheduleCode()), DoctorSchedule::getScheduleCode, bo.getScheduleCode())
                .eq(bo.getStatus() != null, DoctorSchedule::getStatus, bo.getStatus())
                .orderByDesc(DoctorSchedule::getSlotDate);
        if (StringUtils.isNotBlank(bo.getDoctorCode()) || StringUtils.isNotBlank(bo.getDoctorName())) {
            QueryWrapper<Doctor> dq = new QueryWrapper<>();
            dq.lambda()
                    .like(StringUtils.isNotBlank(bo.getDoctorCode()), Doctor::getDoctorCode, bo.getDoctorCode())
                    .like(StringUtils.isNotBlank(bo.getDoctorName()), Doctor::getName, bo.getDoctorName());
            List<Doctor> doctors = iDoctorService.list(dq);
            if (doctors.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(DoctorSchedule::getDoctorId, doctors.stream().map(Doctor::getId).collect(Collectors.toList()));
        }
        return iDoctorScheduleService.page(page, qw).convert(this::toScheduleAdminVo);
    }

    @Override
    public DoctorScheduleAdminVo adminScheduleInfo(IdBo bo) {
        DoctorSchedule entity = iDoctorScheduleService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toScheduleAdminVo(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminScheduleSave(DoctorScheduleSaveBo bo) {
        DoctorSchedule entity = new DoctorSchedule();
        entity.setScheduleCode(StringUtils.isNotBlank(bo.getScheduleCode()) ? bo.getScheduleCode() : "SC" + GenUtil.genOrderNo());
        entity.setDoctorId(bo.getDoctorId());
        entity.setSlotDate(bo.getSlotDate());
        entity.setStartTime(bo.getStartTime());
        entity.setEndTime(bo.getEndTime());
        entity.setSlotLabel(buildSlotLabel(bo.getSlotLabel(), bo.getSlotDate(), bo.getStartTime(), bo.getEndTime()));
        entity.setCapacity(bo.getCapacity() != null ? bo.getCapacity() : 5);
        entity.setBookedCount(0);
        entity.setStatus(bo.getStatus() != null ? bo.getStatus() : SCHEDULE_AVAILABLE);
        iDoctorScheduleService.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminScheduleUpdate(DoctorScheduleSaveBo bo) {
        DoctorSchedule entity = iDoctorScheduleService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (StringUtils.isNotBlank(bo.getScheduleCode())) {
            entity.setScheduleCode(bo.getScheduleCode());
        }
        entity.setDoctorId(bo.getDoctorId());
        entity.setSlotDate(bo.getSlotDate());
        entity.setStartTime(bo.getStartTime());
        entity.setEndTime(bo.getEndTime());
        entity.setSlotLabel(buildSlotLabel(bo.getSlotLabel(), bo.getSlotDate(), bo.getStartTime(), bo.getEndTime()));
        if (bo.getCapacity() != null) {
            entity.setCapacity(bo.getCapacity());
        }
        if (bo.getStatus() != null) {
            entity.setStatus(bo.getStatus());
        }
        iDoctorScheduleService.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminScheduleDelete(IdBo bo) {
        iDoctorScheduleService.removeById(bo.getId());
    }

    // ========== Admin 休息/停诊 ==========

    @Override
    public IPage<DoctorLeaveAdminVo> adminLeavePage(DoctorLeavePageBo bo) {
        Page<DoctorLeave> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<DoctorLeave> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(bo.getLeaveType() != null, DoctorLeave::getLeaveType, bo.getLeaveType())
                .eq(bo.getStatus() != null, DoctorLeave::getStatus, bo.getStatus())
                .orderByDesc(DoctorLeave::getLeaveDate)
                .orderByDesc(DoctorLeave::getId);
        if (StringUtils.isNotBlank(bo.getLeaveDate())) {
            qw.lambda().eq(DoctorLeave::getLeaveDate, parseBookDate(bo.getLeaveDate()));
        }
        if (StringUtils.isNotBlank(bo.getDoctorName())) {
            List<Doctor> doctors = iDoctorService.list(new QueryWrapper<Doctor>().lambda()
                    .like(Doctor::getName, bo.getDoctorName()));
            if (doctors.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().in(DoctorLeave::getDoctorId, doctors.stream().map(Doctor::getId).collect(Collectors.toList()));
        }
        return iDoctorLeaveService.page(page, qw).convert(this::toLeaveAdminVo);
    }

    @Override
    public DoctorLeaveAdminVo adminLeaveInfo(IdBo bo) {
        DoctorLeave entity = iDoctorLeaveService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toLeaveAdminVo(entity);
    }

    @Override
    public DoctorLeaveConflictVo adminLeaveConflictCheck(DoctorLeaveSaveBo bo) {
        DoctorLeaveConflictVo vo = new DoctorLeaveConflictVo();
        if (bo.getStatus() != null && bo.getStatus() != LEAVE_STATUS_ACTIVE) {
            vo.setAffectedCount(0);
            return vo;
        }
        vo.setAffectedCount(findConflictingAppointments(bo).size());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DoctorLeaveSaveResultVo adminLeaveSave(DoctorLeaveSaveBo bo) {
        DoctorLeave entity = buildLeaveEntity(bo, null);
        iDoctorLeaveService.save(entity);
        return afterLeaveSaved(entity, bo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DoctorLeaveSaveResultVo adminLeaveUpdate(DoctorLeaveSaveBo bo) {
        DoctorLeave existing = iDoctorLeaveService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        DoctorLeave entity = buildLeaveEntity(bo, existing);
        entity.setId(existing.getId());
        entity.setLeaveCode(existing.getLeaveCode());
        iDoctorLeaveService.updateById(entity);
        if (Objects.equals(entity.getLeaveType(), LEAVE_TYPE_DAY)) {
            iDoctorLeaveService.update(new LambdaUpdateWrapper<DoctorLeave>()
                    .eq(DoctorLeave::getId, entity.getId())
                    .set(DoctorLeave::getSlotCode, null));
            entity.setSlotCode(null);
        }
        return afterLeaveSaved(entity, bo);
    }

    private DoctorLeaveSaveResultVo afterLeaveSaved(DoctorLeave entity, DoctorLeaveSaveBo bo) {
        DoctorLeaveSaveResultVo result = new DoctorLeaveSaveResultVo();
        result.setId(entity.getId());
        result.setReleasedCount(0);
        result.setNotifiedCount(0);
        if (!Objects.equals(entity.getStatus(), LEAVE_STATUS_ACTIVE)) {
            return result;
        }
        boolean notify = Boolean.TRUE.equals(bo.getNotifyPatients());
        List<Consultation> conflicts = findConflictingAppointments(bo);
        if (conflicts.isEmpty()) {
            return result;
        }
        Doctor doctor = iDoctorService.getById(entity.getDoctorId());
        String doctorName = doctor != null ? doctor.getName() : "医生";
        String reason = StringUtils.defaultIfBlank(entity.getReason(), "医生休息/停诊");
        int notified = 0;
        for (Consultation c : conflicts) {
            String slotLabel = formatBookSlotLabel(c.getBookTime());
            releaseAppointmentForLeave(c);
            if (notify && c.getUserId() != null) {
                notificationTemplateService.sendConsultationLeaveReschedule(
                        c.getUserId(), c.getId(), doctorName, slotLabel, reason);
                notified++;
            }
        }
        result.setReleasedCount(conflicts.size());
        result.setNotifiedCount(notified);
        return result;
    }

    private List<Consultation> findConflictingAppointments(DoctorLeaveSaveBo bo) {
        if (bo.getDoctorId() == null || StringUtils.isBlank(bo.getLeaveDate())) {
            return Collections.emptyList();
        }
        LocalDate leaveDate = parseBookDate(bo.getLeaveDate());
        LocalDateTime dayStart = leaveDate.atStartOfDay();
        LocalDateTime dayEnd = leaveDate.plusDays(1).atStartOfDay();
        QueryWrapper<Consultation> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(Consultation::getBookDoctorId, bo.getDoctorId())
                .eq(Consultation::getStatus, STATUS_BOOKED)
                .ge(Consultation::getBookTime, dayStart)
                .lt(Consultation::getBookTime, dayEnd);
        List<Consultation> list = iConsultationService.list(qw);
        int leaveType = bo.getLeaveType() != null ? bo.getLeaveType() : LEAVE_TYPE_DAY;
        if (leaveType == LEAVE_TYPE_DAY) {
            return list;
        }
        LocalTime[] range;
        try {
            range = parseLeaveTimeRange(bo.getSlotCode());
        } catch (BizException e) {
            return Collections.emptyList();
        }
        LocalTime leaveStart = range[0];
        LocalTime leaveEnd = range[1];
        return list.stream()
                .filter(c -> {
                    if (c.getBookTime() == null) {
                        return false;
                    }
                    LocalTime bookStart = c.getBookTime().toLocalTime();
                    // 预约按整点小时段，判断与停诊区间是否重叠
                    LocalTime bookEnd = bookStart.plusHours(1);
                    return bookStart.isBefore(leaveEnd) && leaveStart.isBefore(bookEnd);
                })
                .collect(Collectors.toList());
    }

    private void releaseAppointmentForLeave(Consultation c) {
        Integer nextStatus = STATUS_DIAGNOSED;
        iConsultationService.update(new LambdaUpdateWrapper<Consultation>()
                .eq(Consultation::getId, c.getId())
                .set(Consultation::getStatus, nextStatus)
                .set(Consultation::getBookDoctorId, null)
                .set(Consultation::getBookScheduleId, null)
                .set(Consultation::getBookTime, null)
                .set(Consultation::getSymptomSummary,
                        StringUtils.defaultIfBlank(c.getSymptomSummary(), "预约") + "（因医生停诊已取消，请重新预约）"));
    }

    private String formatBookSlotLabel(LocalDateTime bookTime) {
        if (bookTime == null) {
            return "";
        }
        return bookTime.toLocalDate().format(DATE_FMT) + " "
                + String.format("%02d:00-%02d:00", bookTime.getHour(), bookTime.getHour() + 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminLeaveDelete(IdBo bo) {
        iDoctorLeaveService.removeById(bo.getId());
    }

    private DoctorLeave buildLeaveEntity(DoctorLeaveSaveBo bo, DoctorLeave existing) {
        Doctor doctor = iDoctorService.getById(bo.getDoctorId());
        if (doctor == null) {
            throw new BizException("医生不存在");
        }
        int leaveType = bo.getLeaveType() != null ? bo.getLeaveType() : LEAVE_TYPE_DAY;
        if (leaveType != LEAVE_TYPE_DAY && leaveType != LEAVE_TYPE_SLOT) {
            throw new BizException("休息类型无效");
        }
        String slotCode = null;
        if (leaveType == LEAVE_TYPE_SLOT) {
            LocalTime[] range = parseLeaveTimeRange(bo.getSlotCode());
            slotCode = formatLeaveSlotCode(range[0], range[1]);
        }
        DoctorLeave entity = existing != null ? existing : new DoctorLeave();
        if (existing == null) {
            entity.setLeaveCode("LV" + GenUtil.genOrderNo());
        }
        entity.setDoctorId(bo.getDoctorId());
        entity.setLeaveDate(parseBookDate(bo.getLeaveDate()));
        entity.setLeaveType(leaveType);
        entity.setSlotCode(slotCode);
        entity.setReason(StringUtils.trimToNull(bo.getReason()));
        entity.setStatus(bo.getStatus() != null ? bo.getStatus() : LEAVE_STATUS_ACTIVE);
        return entity;
    }

    /** 停诊时段：支持 10:00-11:30；兼容旧值 09:00（按整点一小时） */
    private LocalTime[] parseLeaveTimeRange(String raw) {
        String text = StringUtils.trimToEmpty(raw);
        if (StringUtils.isBlank(text)) {
            throw new BizException("请选择停诊时段");
        }
        String startText;
        String endText;
        int dash = text.indexOf('-');
        if (dash > 0) {
            startText = text.substring(0, dash).trim();
            endText = text.substring(dash + 1).trim();
        } else {
            // 旧数据：仅存开始整点，默认一小时
            startText = text.length() >= 5 ? text.substring(0, 5) : text;
            LocalTime startOnly = parseClockTime(startText, "开始时间");
            return new LocalTime[]{startOnly, startOnly.plusHours(1)};
        }
        LocalTime start = parseClockTime(startText, "开始时间");
        LocalTime end = parseClockTime(endText, "结束时间");
        if (!end.isAfter(start)) {
            throw new BizException("结束时间必须晚于开始时间");
        }
        return new LocalTime[]{start, end};
    }

    private LocalTime parseClockTime(String text, String label) {
        String t = StringUtils.trimToEmpty(text);
        if (t.length() >= 5) {
            t = t.substring(0, 5);
        }
        try {
            return LocalTime.parse(t, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            throw new BizException(label + "格式错误，请使用 HH:mm");
        }
    }

    private String formatLeaveSlotCode(LocalTime start, LocalTime end) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return start.format(fmt) + "-" + end.format(fmt);
    }

    private boolean leaveRangeOverlaps(String leaveSlotCode, LocalTime slotStart, LocalTime slotEnd) {
        if (StringUtils.isBlank(leaveSlotCode) || slotStart == null || slotEnd == null) {
            return false;
        }
        try {
            LocalTime[] range = parseLeaveTimeRange(leaveSlotCode);
            return range[0].isBefore(slotEnd) && slotStart.isBefore(range[1]);
        } catch (BizException e) {
            return false;
        }
    }

    private DoctorLeaveAdminVo toLeaveAdminVo(DoctorLeave e) {
        DoctorLeaveAdminVo vo = new DoctorLeaveAdminVo();
        BeanUtils.copyProperties(e, vo);
        Doctor doctor = iDoctorService.getById(e.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getName());
            vo.setDoctorCode(doctor.getDoctorCode());
        }
        return vo;
    }

    // ========== 私有方法 ==========

    private Consultation getUserConsultation(Long userId, Long id) {
        Consultation entity = iConsultationService.getById(id);
        if (entity == null || !Objects.equals(entity.getUserId(), userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return entity;
    }

    private Map<String, String> loadAiConfigMap() {
        List<ConsultationAiConfig> list = iConsultationAiConfigService.list();
        Map<String, String> map = new HashMap<String, String>();
        for (ConsultationAiConfig c : list) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        return map;
    }

    private void saveRecommendedDrugs(Long consultId, List<String> drugCodes) {
        if (drugCodes == null || drugCodes.isEmpty()) {
            return;
        }
        List<Drug> drugs = iDrugService.list(new QueryWrapper<Drug>().lambda()
                .in(Drug::getDrugCode, drugCodes)
                .eq(Drug::getStatus, STATUS_ENABLED));
        int order = 0;
        for (String code : drugCodes) {
            for (Drug drug : drugs) {
                if (code.equals(drug.getDrugCode())) {
                    ConsultationDrug cd = new ConsultationDrug();
                    cd.setConsultId(consultId);
                    cd.setDrugId(drug.getId());
                    cd.setUsage(drug.getUsage());
                    cd.setSortOrder(order++);
                    iConsultationDrugService.save(cd);
                    break;
                }
            }
        }
    }

    private List<DrugRecommendVo> loadMedications(Long consultId) {
        List<ConsultationDrug> links = iConsultationDrugService.list(new QueryWrapper<ConsultationDrug>().lambda()
                .eq(ConsultationDrug::getConsultId, consultId)
                .orderByAsc(ConsultationDrug::getSortOrder));
        if (links.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> drugIds = links.stream().map(ConsultationDrug::getDrugId).collect(Collectors.toList());
        Map<Long, Drug> drugMap = iDrugService.listByIds(drugIds).stream()
                .collect(Collectors.toMap(Drug::getId, d -> d, (a, b) -> a));
        List<DrugRecommendVo> result = new ArrayList<DrugRecommendVo>();
        for (ConsultationDrug link : links) {
            Drug drug = drugMap.get(link.getDrugId());
            if (drug == null) {
                continue;
            }
            DrugRecommendVo vo = new DrugRecommendVo();
            vo.setId(drug.getId());
            vo.setDrugCode(drug.getDrugCode());
            vo.setName(drug.getName());
            vo.setUsage(StringUtils.defaultIfBlank(link.getUsage(), drug.getUsage()));
            vo.setIndication(drug.getIndication());
            vo.setNotes(drug.getNotes());
            result.add(vo);
        }
        return result;
    }

    private String buildSlotLabel(String label, LocalDate date, java.time.LocalTime start, java.time.LocalTime end) {
        if (StringUtils.isNotBlank(label)) {
            return label;
        }
        String dayPrefix = date.equals(LocalDate.now()) ? "今天" : (date.equals(LocalDate.now().plusDays(1)) ? "明天" : date.format(DATE_FMT));
        return dayPrefix + " " + start.toString().substring(0, 5) + "-" + end.toString().substring(0, 5);
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }

    private SymptomTagVo toTagVo(SymptomTag e) {
        SymptomTagVo vo = new SymptomTagVo();
        vo.setId(e.getId());
        vo.setTagCode(e.getTagCode());
        vo.setName(e.getName());
        vo.setCategory(e.getCategory());
        return vo;
    }

    private SymptomTagAdminVo toTagAdminVo(SymptomTag e) {
        SymptomTagAdminVo vo = new SymptomTagAdminVo();
        BeanUtils.copyProperties(e, vo);
        return vo;
    }

    private ConsultationHistoryVo toHistoryVo(Consultation e) {
        ConsultationHistoryVo vo = new ConsultationHistoryVo();
        vo.setId(e.getId());
        vo.setConsultCode(e.getConsultCode());
        vo.setDate(e.getCreateTime() != null ? e.getCreateTime().format(DATE_FMT) : "");
        vo.setSymptoms(StringUtils.defaultIfBlank(e.getSymptomSummary(), e.getDescription()));
        vo.setConclusion(e.getConclusion());
        return vo;
    }

    private ConsultationDetailVo toDetailVo(Consultation e) {
        ConsultationDetailVo vo = new ConsultationDetailVo();
        vo.setId(e.getId());
        vo.setConsultCode(e.getConsultCode());
        vo.setConclusion(e.getConclusion());
        vo.setDiagnosis(e.getConclusion());
        vo.setReliability(e.getReliability());
        vo.setAnalysis(e.getAnalysis());
        vo.setRiskLevel(e.getRiskLevel());
        vo.setAdvice(e.getAdvice());
        vo.setMedications(loadMedications(e.getId()));
        return vo;
    }

    private DoctorVo toDoctorVo(Doctor d) {
        DoctorVo vo = new DoctorVo();
        vo.setId(d.getId());
        vo.setDoctorCode(d.getDoctorCode());
        vo.setName(d.getName());
        vo.setTitle(d.getTitle());
        vo.setDept(d.getDept());
        vo.setSpecialty(d.getSpecialty());
        vo.setAvatar(d.getAvatar());
        vo.setConsultFee(resolveConsultFee(d));
        return vo;
    }

    private DrugAdminVo toDrugAdminVo(Drug e) {
        DrugAdminVo vo = new DrugAdminVo();
        BeanUtils.copyProperties(e, vo);
        return vo;
    }

    private ConsultationRecordVo toRecordVo(Consultation e) {
        ConsultationRecordVo vo = new ConsultationRecordVo();
        BeanUtils.copyProperties(e, vo);
        UserEntity user = iUserService.getById(e.getUserId());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
        }
        if (e.getBookDoctorId() != null) {
            Doctor doctor = iDoctorService.getById(e.getBookDoctorId());
            if (doctor != null) {
                vo.setBookDoctorName(doctor.getName());
            }
        }
        if (e.getBookScheduleId() != null) {
            DoctorSchedule schedule = iDoctorScheduleService.getById(e.getBookScheduleId());
            if (schedule != null) {
                vo.setBookSlotLabel(schedule.getSlotLabel());
            }
        } else if (e.getBookTime() != null) {
            LocalTime t = e.getBookTime().toLocalTime();
            vo.setBookSlotLabel(e.getBookTime().toLocalDate().format(DATE_FMT)
                    + " " + String.format("%02d:00-%02d:00", t.getHour(), t.getHour() + 1));
        }
        List<DrugRecommendVo> meds = loadMedications(e.getId());
        vo.setDrugNames(meds.stream().map(DrugRecommendVo::getName).collect(Collectors.toList()));
        return vo;
    }

    private ConsultationAiConfigVo toAiConfigVo(ConsultationAiConfig e) {
        ConsultationAiConfigVo vo = new ConsultationAiConfigVo();
        BeanUtils.copyProperties(e, vo);
        return vo;
    }

    private DoctorAdminVo toDoctorAdminVo(Doctor e) {
        DoctorAdminVo vo = new DoctorAdminVo();
        BeanUtils.copyProperties(e, vo);
        if (e.getUserId() != null) {
            UserEntity user = iUserService.getById(e.getUserId());
            if (user != null) {
                vo.setBoundUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
                vo.setBoundUserPhone(user.getPhone());
            }
        }
        return vo;
    }

    private DoctorScheduleAdminVo toScheduleAdminVo(DoctorSchedule e) {
        DoctorScheduleAdminVo vo = new DoctorScheduleAdminVo();
        BeanUtils.copyProperties(e, vo);
        Doctor doctor = iDoctorService.getById(e.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getName());
            vo.setDoctorCode(doctor.getDoctorCode());
        }
        return vo;
    }
}
