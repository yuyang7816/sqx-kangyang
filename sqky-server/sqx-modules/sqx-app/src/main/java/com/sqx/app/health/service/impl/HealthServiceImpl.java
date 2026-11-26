package com.sqx.app.health.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.health.db.service.*;
import com.sqx.app.health.domain.bo.*;
import com.sqx.app.health.domain.entity.*;
import com.sqx.app.health.domain.vo.*;
import com.sqx.app.health.service.AlertService;
import com.sqx.app.health.service.HealthAlertEvaluator;
import com.sqx.app.health.service.HealthMetricThresholds;
import com.sqx.app.health.service.HealthService;
import com.sqx.app.utils.DateUtil;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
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
public class HealthServiceImpl implements HealthService {

    private static final int BINDING_PENDING = 0;
    private static final int BINDING_CONFIRMED = 1;
    private static final int BINDING_REJECTED = 2;
    private static final int BINDING_UNBOUND = 3;
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private IHealthProfileService iHealthProfileService;
    @Resource
    private IRelativeBindingService iRelativeBindingService;
    @Resource
    private IHealthRecordService iHealthRecordService;
    @Resource
    private IAlertRuleService iAlertRuleService;
    @Resource
    private IAlertEventService iAlertEventService;
    @Resource
    private IUserService iUserService;
    @Resource
    private AlertService alertService;

    @Override
    public HealthProfileVo getProfile(Long userId) {
        HealthProfile profile = getOrInitProfile(userId);
        UserEntity user = iUserService.getById(userId);
        // 个人资料（user）与健康档案（health_profile）分表：档案空字段用个人资料回填并落库
        if (fillIdentityGapsFromUser(profile, user)) {
            iHealthProfileService.updateById(profile);
        }
        return toProfileVo(profile, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveProfile(Long userId, HealthProfileSaveBo bo) {
        UserEntity user = iUserService.getById(userId);
        if (user == null || user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再完善健康档案");
        }
        HealthProfile profile = iHealthProfileService.getOne(new QueryWrapper<HealthProfile>().lambda()
                .eq(HealthProfile::getUserId, userId));
        if (profile == null) {
            profile = new HealthProfile();
            profile.setProfileCode("HP" + GenUtil.genOrderNo());
            profile.setUserId(userId);
            profile.setCommunityId(user.getCommunityId());
        } else if (profile.getCommunityId() == null) {
            profile.setCommunityId(user.getCommunityId());
        }
        profile.setName(bo.getName());
        profile.setAge(bo.getAge());
        profile.setGender(bo.getGender());
        profile.setBloodType(bo.getBloodType());
        profile.setHeight(bo.getHeight());
        profile.setWeight(bo.getWeight());
        profile.setContactPhone(StringUtils.isNotBlank(bo.getPhone()) ? bo.getPhone() : profile.getContactPhone());
        profile.setAllergies(bo.getAllergies());
        List<String> diseases = bo.getDiseases() != null ? bo.getDiseases() : bo.getChronicDiseases();
        if (diseases != null) {
            profile.setChronicDiseases(JSON.toJSONString(diseases));
        }
        iHealthProfileService.saveOrUpdate(profile);
    }

    @Override
    public IPage<HealthProfileVo> adminProfilePage(HealthProfilePageBo bo) {
        Page<HealthProfile> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<HealthProfile> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getProfileCode()), HealthProfile::getProfileCode, bo.getProfileCode())
                .like(StringUtils.isNotBlank(bo.getName()), HealthProfile::getName, bo.getName())
                .like(StringUtils.isNotBlank(bo.getContactPhone()), HealthProfile::getContactPhone, bo.getContactPhone())
                .eq(bo.getCommunityId() != null, HealthProfile::getCommunityId, bo.getCommunityId())
                .orderByDesc(HealthProfile::getUpdateTime);
        return iHealthProfileService.page(page, qw).convert(p -> {
            UserEntity user = iUserService.getById(p.getUserId());
            return toProfileVo(p, user);
        });
    }

    @Override
    public HealthProfileVo adminProfileInfo(HealthProfileInfoBo bo) {
        HealthProfile profile = iHealthProfileService.getById(bo.getId());
        if (profile == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        UserEntity user = iUserService.getById(profile.getUserId());
        return toProfileVo(profile, user);
    }

    @Override
    public List<RelativeVo> listRelatives(Long userId) {
        List<RelativeBinding> bindings = iRelativeBindingService.list(new QueryWrapper<RelativeBinding>().lambda()
                .eq(RelativeBinding::getApplicantUserId, userId)
                .in(RelativeBinding::getStatus, BINDING_PENDING, BINDING_CONFIRMED)
                .orderByDesc(RelativeBinding::getCreateTime));
        if (bindings.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> targetIds = bindings.stream().map(RelativeBinding::getTargetUserId).collect(Collectors.toSet());
        Map<Long, UserEntity> userMap = iUserService.listByIds(targetIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u));
        Map<Long, HealthProfile> profileMap = iHealthProfileService.list(new QueryWrapper<HealthProfile>().lambda()
                .in(HealthProfile::getUserId, targetIds)).stream()
                .collect(Collectors.toMap(HealthProfile::getUserId, p -> p));
        List<RelativeVo> result = new ArrayList<>();
        for (RelativeBinding b : bindings) {
            RelativeVo vo = new RelativeVo();
            vo.setRequestId(b.getId());
            vo.setUserId(b.getTargetUserId());
            vo.setRelation(b.getRelation());
            vo.setStatus(b.getStatus());
            vo.setBindingCode(b.getBindingCode());
            HealthProfile hp = profileMap.get(b.getTargetUserId());
            if (hp != null && StringUtils.isNotBlank(hp.getName())) {
                vo.setName(hp.getName());
            } else {
                UserEntity u = userMap.get(b.getTargetUserId());
                vo.setName(u != null ? StringUtils.defaultIfBlank(u.getRealName(), u.getUserName()) : "用户");
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<RelativeVo> listPendingRelativeRequests(Long userId) {
        List<RelativeBinding> bindings = iRelativeBindingService.list(new QueryWrapper<RelativeBinding>().lambda()
                .eq(RelativeBinding::getTargetUserId, userId)
                .eq(RelativeBinding::getStatus, BINDING_PENDING)
                .orderByDesc(RelativeBinding::getCreateTime));
        if (bindings.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> applicantIds = bindings.stream().map(RelativeBinding::getApplicantUserId).collect(Collectors.toSet());
        Map<Long, UserEntity> userMap = iUserService.listByIds(applicantIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u));
        Map<Long, HealthProfile> profileMap = iHealthProfileService.list(new QueryWrapper<HealthProfile>().lambda()
                .in(HealthProfile::getUserId, applicantIds)).stream()
                .collect(Collectors.toMap(HealthProfile::getUserId, p -> p));
        List<RelativeVo> result = new ArrayList<>();
        for (RelativeBinding b : bindings) {
            RelativeVo vo = new RelativeVo();
            vo.setRequestId(b.getId());
            vo.setUserId(b.getApplicantUserId());
            vo.setRelation(b.getRelation());
            vo.setStatus(b.getStatus());
            vo.setBindingCode(b.getBindingCode());
            HealthProfile hp = profileMap.get(b.getApplicantUserId());
            if (hp != null && StringUtils.isNotBlank(hp.getName())) {
                vo.setName(hp.getName());
            } else {
                UserEntity u = userMap.get(b.getApplicantUserId());
                vo.setName(u != null ? StringUtils.defaultIfBlank(u.getRealName(), u.getUserName()) : "用户");
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindRelative(Long userId, String phone) {
        if (StringUtils.isBlank(phone)) {
            throw new BizException("手机号不能为空");
        }
        UserEntity target = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getPhone, phone));
        if (target == null) {
            throw new BizException(AppError.PHONE_NOT_REGISTER);
        }
        if (target.getUserId().equals(userId)) {
            throw new BizException("不能绑定自己");
        }
        RelativeBinding exists = iRelativeBindingService.getOne(new QueryWrapper<RelativeBinding>().lambda()
                .eq(RelativeBinding::getApplicantUserId, userId)
                .eq(RelativeBinding::getTargetUserId, target.getUserId())
                .in(RelativeBinding::getStatus, BINDING_PENDING, BINDING_CONFIRMED));
        if (exists != null) {
            throw new BizException(exists.getStatus() == BINDING_CONFIRMED ? "已绑定该家属" : "绑定请求待确认");
        }
        RelativeBinding binding = new RelativeBinding();
        binding.setBindingCode("RB" + GenUtil.genOrderNo());
        binding.setApplicantUserId(userId);
        binding.setTargetUserId(target.getUserId());
        binding.setStatus(BINDING_PENDING);
        iRelativeBindingService.save(binding);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmRelative(Long userId, Long requestId, boolean accept) {
        RelativeBinding binding = iRelativeBindingService.getById(requestId);
        if (binding == null || !binding.getTargetUserId().equals(userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (binding.getStatus() != BINDING_PENDING) {
            throw new BizException("绑定请求已处理");
        }
        binding.setStatus(accept ? BINDING_CONFIRMED : BINDING_REJECTED);
        iRelativeBindingService.updateById(binding);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindRelative(Long userId, Long targetUserId) {
        RelativeBinding binding = iRelativeBindingService.getOne(new QueryWrapper<RelativeBinding>().lambda()
                .eq(RelativeBinding::getApplicantUserId, userId)
                .eq(RelativeBinding::getTargetUserId, targetUserId)
                .eq(RelativeBinding::getStatus, BINDING_CONFIRMED));
        if (binding == null) {
            binding = iRelativeBindingService.getOne(new QueryWrapper<RelativeBinding>().lambda()
                    .eq(RelativeBinding::getApplicantUserId, userId)
                    .eq(RelativeBinding::getTargetUserId, targetUserId)
                    .eq(RelativeBinding::getStatus, BINDING_PENDING));
        }
        if (binding == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        binding.setStatus(BINDING_UNBOUND);
        iRelativeBindingService.updateById(binding);
    }

    @Override
    public RelativeHealthVo relativeDetail(Long userId, Long targetUserId) {
        assertRelativeAccess(userId, targetUserId);
        RelativeHealthVo vo = new RelativeHealthVo();
        HealthProfile profile = getOrInitProfile(targetUserId);
        UserEntity user = iUserService.getById(targetUserId);
        Map<String, Object> profileMap = new LinkedHashMap<>();
        profileMap.put("name", StringUtils.defaultIfBlank(profile.getName(),
                user != null ? StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()) : ""));
        profileMap.put("age", profile.getAge());
        profileMap.put("relation", findRelation(userId, targetUserId));
        profileMap.put("avatar", user != null ? user.getAvatar() : "");
        profileMap.put("phone", StringUtils.defaultIfBlank(profile.getContactPhone(),
                user != null ? user.getPhone() : ""));
        profileMap.put("address", "");
        vo.setProfile(profileMap);
        vo.setRealtime(buildRealtimeMetrics(targetUserId));
        vo.setTrend7(buildTrend7(targetUserId));
        HealthRecord latest = getLatestRecord(targetUserId, null);
        vo.setUpdatedAt(latest != null ? latest.getRecordTime().format(DT_FMT) : DateUtil.now());
        return vo;
    }

    @Override
    public HealthDataVo healthData(Long viewerId, String type, String range, Long targetUserId) {
        Long dataUserId = targetUserId != null ? targetUserId : viewerId;
        if (!dataUserId.equals(viewerId)) {
            assertRelativeAccess(viewerId, dataUserId);
        }
        LocalDateTime[] window = resolveRange(range);
        List<HealthRecord> records = queryRecords(dataUserId, type, window[0], window[1]);
        HealthDataVo vo = new HealthDataVo();
        vo.setTrend(buildTrendFromRecords(records, type, window[0], window[1]));
        vo.setRecords(records.stream().map(this::toRecordVo).collect(Collectors.toList()));
        vo.setThresholds(HealthMetricThresholds.toPublicJson(
                HealthMetricThresholds.fromAlertRules(listEnabledAlertRules(null))));
        return vo;
    }

    @Override
    public HealthDetailVo healthDetail(Long userId, String type, String startDate, String endDate) {
        LocalDateTime start = parseDateStart(startDate);
        LocalDateTime end = parseDateEnd(endDate);
        List<HealthRecord> records = queryRecords(userId, type, start, end);
        HealthDetailVo vo = new HealthDetailVo();
        vo.setRecords(records.stream().map(this::toRecordVo).collect(Collectors.toList()));
        vo.setTrend(buildTrendFromRecords(records, type, start, end));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HealthRecordVo addRecord(Long userId, HealthRecordAddBo bo, String source, Long deviceBindingId) {
        String metricType = StringUtils.defaultIfBlank(bo.getType(), "blood_pressure");
        validateRecordInput(metricType, bo);
        UserEntity user = iUserService.getById(userId);
        List<AlertRule> rules = resolveEvaluationRules(metricType);
        String status = HealthAlertEvaluator.evaluateStatus(metricType, bo.getValue(),
                bo.getSystolic(), bo.getDiastolic(), rules);
        HealthRecord record = new HealthRecord();
        record.setRecordCode("HR" + GenUtil.genOrderNo());
        record.setUserId(userId);
        record.setCommunityId(user != null ? user.getCommunityId() : null);
        record.setMetricType(metricType);
        record.setValue(bo.getValue());
        record.setSystolic(bo.getSystolic());
        record.setDiastolic(bo.getDiastolic());
        record.setUnit(resolveUnit(metricType));
        record.setRecordTime(parseRecordTime(bo.getRecordTime()));
        record.setSource(StringUtils.defaultIfBlank(source, "manual"));
        record.setDeviceBindingId(deviceBindingId);
        record.setStatus(status);
        iHealthRecordService.save(record);
        alertService.evaluateAndAlert(record);
        return toRecordVo(record);
    }

    /** 判定规则来自管理端「预警规则」（启用中）；无规则时回落代码默认阈值 */
    private List<AlertRule> resolveEvaluationRules(String metricType) {
        List<AlertRule> rules = listEnabledAlertRules(metricType);
        if (!rules.isEmpty()) {
            return rules;
        }
        return HealthMetricThresholds.toAlertRules(HealthMetricThresholds.defaults()).stream()
                .filter(r -> metricType == null || metricType.equals(r.getMetricType()))
                .collect(Collectors.toList());
    }

    private List<AlertRule> listEnabledAlertRules(String metricType) {
        return iAlertRuleService.list(new QueryWrapper<AlertRule>().lambda()
                .eq(AlertRule::getStatus, 1)
                .eq(StringUtils.isNotBlank(metricType), AlertRule::getMetricType, metricType)
                .orderByAsc(AlertRule::getId));
    }

    @Override
    public IPage<AlertRuleVo> alertRulePage(AlertRulePageBo bo) {
        Page<AlertRule> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<AlertRule> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getRuleCode()), AlertRule::getRuleCode, bo.getRuleCode())
                .like(StringUtils.isNotBlank(bo.getRuleName()), AlertRule::getRuleName, bo.getRuleName())
                .eq(StringUtils.isNotBlank(bo.getMetricType()), AlertRule::getMetricType, bo.getMetricType())
                .eq(bo.getStatus() != null, AlertRule::getStatus, bo.getStatus())
                .orderByDesc(AlertRule::getUpdateTime);
        return iAlertRuleService.page(page, qw).convert(this::toAlertRuleVo);
    }

    @Override
    public void saveAlertRule(AlertRuleSaveBo bo) {
        if (StringUtils.isBlank(bo.getRuleCode())) {
            bo.setRuleCode("AR" + GenUtil.genOrderNo());
        }
        long exists = iAlertRuleService.count(new QueryWrapper<AlertRule>().lambda()
                .eq(AlertRule::getRuleCode, bo.getRuleCode()));
        if (exists > 0) {
            throw new BizException("规则编码已存在");
        }
        AlertRule entity = new AlertRule();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getAlertLevel() == null) {
            entity.setAlertLevel(1);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iAlertRuleService.save(entity);
    }

    @Override
    public void updateAlertRule(AlertRuleUpdateBo bo) {
        AlertRule existing = iAlertRuleService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        AlertRule entity = new AlertRule();
        BeanUtils.copyProperties(bo, entity);
        iAlertRuleService.updateById(entity);
    }

    @Override
    public AlertRuleVo alertRuleInfo(AlertRuleInfoBo bo) {
        AlertRule entity = iAlertRuleService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toAlertRuleVo(entity);
    }

    @Override
    public void deleteAlertRule(AlertRuleInfoBo bo) {
        iAlertRuleService.removeById(bo.getId());
    }

    @Override
    public IPage<AlertEventVo> alertEventPage(AlertEventPageBo bo) {
        Page<AlertEvent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<AlertEvent> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getEventCode()), AlertEvent::getEventCode, bo.getEventCode())
                .eq(StringUtils.isNotBlank(bo.getMetricType()), AlertEvent::getMetricType, bo.getMetricType())
                .orderByDesc(AlertEvent::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            UserEntity user = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                    .eq(UserEntity::getPhone, bo.getUserPhone()));
            if (user == null) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().eq(AlertEvent::getUserId, user.getUserId());
        }
        return iAlertEventService.page(page, qw).convert(e -> {
            AlertEventVo vo = new AlertEventVo();
            BeanUtils.copyProperties(e, vo);
            vo.setCreateTime(e.getCreateTime() != null ? e.getCreateTime().format(DT_FMT) : null);
            UserEntity user = iUserService.getById(e.getUserId());
            if (user != null) {
                vo.setUserPhone(user.getPhone());
                vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
            }
            return vo;
        });
    }

    @Override
    public IPage<HealthRecordAdminVo> adminRecordPage(HealthRecordPageBo bo) {
        Page<HealthRecord> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<HealthRecord> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getRecordCode()), HealthRecord::getRecordCode, bo.getRecordCode())
                .eq(StringUtils.isNotBlank(bo.getMetricType()), HealthRecord::getMetricType, bo.getMetricType())
                .eq(StringUtils.isNotBlank(bo.getSource()), HealthRecord::getSource, bo.getSource())
                .eq(bo.getCommunityId() != null, HealthRecord::getCommunityId, bo.getCommunityId())
                .orderByDesc(HealthRecord::getRecordTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            UserEntity user = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                    .eq(UserEntity::getPhone, bo.getUserPhone()));
            if (user == null) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().eq(HealthRecord::getUserId, user.getUserId());
        }
        return iHealthRecordService.page(page, qw).convert(r -> {
            HealthRecordAdminVo vo = new HealthRecordAdminVo();
            BeanUtils.copyProperties(r, vo);
            vo.setRecordTime(r.getRecordTime() != null ? r.getRecordTime().format(DT_FMT) : null);
            UserEntity user = iUserService.getById(r.getUserId());
            if (user != null) {
                vo.setUserPhone(user.getPhone());
                vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
            }
            return vo;
        });
    }

    @Override
    public IPage<RelativeBindingVo> relativeBindingPage(RelativeBindingPageBo bo) {
        Page<RelativeBinding> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<RelativeBinding> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getBindingCode()), RelativeBinding::getBindingCode, bo.getBindingCode())
                .eq(bo.getStatus() != null, RelativeBinding::getStatus, bo.getStatus())
                .orderByDesc(RelativeBinding::getCreateTime);
        applyPhoneFilter(qw, bo.getApplicantPhone(), bo.getTargetPhone());
        return iRelativeBindingService.page(page, qw).convert(this::toRelativeBindingVo);
    }

    private void applyPhoneFilter(QueryWrapper<RelativeBinding> qw, String applicantPhone, String targetPhone) {
        if (StringUtils.isNotBlank(applicantPhone)) {
            UserEntity u = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                    .eq(UserEntity::getPhone, applicantPhone));
            if (u == null) {
                qw.lambda().eq(RelativeBinding::getApplicantUserId, -1L);
            } else {
                qw.lambda().eq(RelativeBinding::getApplicantUserId, u.getUserId());
            }
        }
        if (StringUtils.isNotBlank(targetPhone)) {
            UserEntity u = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                    .eq(UserEntity::getPhone, targetPhone));
            if (u == null) {
                qw.lambda().eq(RelativeBinding::getTargetUserId, -1L);
            } else {
                qw.lambda().eq(RelativeBinding::getTargetUserId, u.getUserId());
            }
        }
    }

    private RelativeBindingVo toRelativeBindingVo(RelativeBinding b) {
        RelativeBindingVo vo = new RelativeBindingVo();
        BeanUtils.copyProperties(b, vo);
        vo.setCreateTime(b.getCreateTime() != null ? b.getCreateTime().format(DT_FMT) : null);
        fillUserInfo(vo, b.getApplicantUserId(), true);
        fillUserInfo(vo, b.getTargetUserId(), false);
        return vo;
    }

    private void fillUserInfo(RelativeBindingVo vo, Long uid, boolean applicant) {
        UserEntity u = iUserService.getById(uid);
        if (u == null) {
            return;
        }
        HealthProfile hp = iHealthProfileService.getOne(new QueryWrapper<HealthProfile>().lambda()
                .eq(HealthProfile::getUserId, uid));
        String name = hp != null && StringUtils.isNotBlank(hp.getName())
                ? hp.getName() : StringUtils.defaultIfBlank(u.getRealName(), u.getUserName());
        if (applicant) {
            vo.setApplicantUserId(uid);
            vo.setApplicantPhone(u.getPhone());
            vo.setApplicantName(name);
        } else {
            vo.setTargetUserId(uid);
            vo.setTargetPhone(u.getPhone());
            vo.setTargetName(name);
        }
    }

    private void assertRelativeAccess(Long viewerId, Long targetUserId) {
        RelativeBinding binding = iRelativeBindingService.getOne(new QueryWrapper<RelativeBinding>().lambda()
                .eq(RelativeBinding::getApplicantUserId, viewerId)
                .eq(RelativeBinding::getTargetUserId, targetUserId)
                .eq(RelativeBinding::getStatus, BINDING_CONFIRMED));
        if (binding == null) {
            throw new BizException("无权查看该家属健康数据");
        }
    }

    private String findRelation(Long applicantId, Long targetId) {
        RelativeBinding b = iRelativeBindingService.getOne(new QueryWrapper<RelativeBinding>().lambda()
                .eq(RelativeBinding::getApplicantUserId, applicantId)
                .eq(RelativeBinding::getTargetUserId, targetId)
                .eq(RelativeBinding::getStatus, BINDING_CONFIRMED));
        return b != null ? StringUtils.defaultIfBlank(b.getRelation(), "家属") : "家属";
    }

    private Map<String, Object> buildRealtimeMetrics(Long userId) {
        Map<String, Object> realtime = new LinkedHashMap<>();
        putMetric(realtime, "heartRate", getLatestRecord(userId, "heart_rate"));
        putMetric(realtime, "bloodPressure", getLatestRecord(userId, "blood_pressure"));
        putMetric(realtime, "bloodSugar", getLatestRecord(userId, "blood_sugar"));
        putMetric(realtime, "sleep", getLatestRecord(userId, "sleep"));
        return realtime;
    }

    private void putMetric(Map<String, Object> map, String key, HealthRecord record) {
        Map<String, Object> item = new LinkedHashMap<>();
        if (record == null) {
            map.put(key, item);
            return;
        }
        if ("blood_pressure".equals(record.getMetricType())) {
            item.put("systolic", record.getSystolic());
            item.put("diastolic", record.getDiastolic());
        } else {
            item.put("value", record.getValue());
        }
        map.put(key, item);
    }

    private List<Map<String, Object>> buildTrend7(Long userId) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(6).withHour(0).withMinute(0).withSecond(0);
        List<HealthRecord> records = queryRecords(userId, null, start, end);
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("day", day.format(DateTimeFormatter.ofPattern("MM/dd")));
            int score = calcDayScore(records, day);
            point.put("score", score);
            trend.add(point);
        }
        return trend;
    }

    private int calcDayScore(List<HealthRecord> records, LocalDate day) {
        long abnormal = records.stream()
                .filter(r -> r.getRecordTime().toLocalDate().equals(day))
                .filter(r -> "high".equals(r.getStatus()) || "low".equals(r.getStatus()))
                .count();
        long total = records.stream()
                .filter(r -> r.getRecordTime().toLocalDate().equals(day)).count();
        if (total == 0) {
            return 80;
        }
        return (int) Math.max(40, 100 - abnormal * 20);
    }

    private HealthRecord getLatestRecord(Long userId, String metricType) {
        QueryWrapper<HealthRecord> qw = new QueryWrapper<>();
        qw.lambda().eq(HealthRecord::getUserId, userId)
                .eq(StringUtils.isNotBlank(metricType), HealthRecord::getMetricType, metricType)
                .orderByDesc(HealthRecord::getRecordTime)
                .last("LIMIT 1");
        return iHealthRecordService.getOne(qw);
    }

    private List<HealthRecord> queryRecords(Long userId, String type, LocalDateTime start, LocalDateTime end) {
        QueryWrapper<HealthRecord> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(HealthRecord::getUserId, userId)
                .eq(StringUtils.isNotBlank(type), HealthRecord::getMetricType, type)
                .ge(start != null, HealthRecord::getRecordTime, start)
                .le(end != null, HealthRecord::getRecordTime, end)
                .orderByDesc(HealthRecord::getRecordTime);
        return iHealthRecordService.list(qw);
    }

    private List<HealthTrendPointVo> buildTrendFromRecords(List<HealthRecord> records,
                                                            String type, LocalDateTime start, LocalDateTime end) {
        Map<String, List<HealthRecord>> byDate = records.stream()
                .collect(Collectors.groupingBy(r -> r.getRecordTime().toLocalDate().format(DATE_FMT),
                        LinkedHashMap::new, Collectors.toList()));
        List<HealthTrendPointVo> trend = new ArrayList<>();
        for (Map.Entry<String, List<HealthRecord>> entry : byDate.entrySet()) {
            HealthRecord latest = entry.getValue().get(0);
            HealthTrendPointVo point = new HealthTrendPointVo();
            point.setDate(entry.getKey());
            if ("blood_pressure".equals(type)) {
                point.setValue(latest.getSystolic() != null
                        ? BigDecimal.valueOf(latest.getSystolic()) : null);
                point.setDiastolic(latest.getDiastolic());
            } else {
                point.setValue(latest.getValue());
            }
            trend.add(point);
        }
        return trend;
    }

    private LocalDateTime[] resolveRange(String range) {
        LocalDate today = LocalDate.now();
        LocalDateTime end;
        LocalDateTime start;
        if ("day".equals(range)) {
            start = today.atStartOfDay();
            end = today.atTime(23, 59, 59);
        } else if ("month".equals(range)) {
            start = today.minusDays(29).atStartOfDay();
            end = today.atTime(23, 59, 59);
        } else {
            start = today.minusDays(6).atStartOfDay();
            end = today.atTime(23, 59, 59);
        }
        return new LocalDateTime[]{start, end};
    }

    private HealthProfile getOrInitProfile(Long userId) {
        HealthProfile profile = iHealthProfileService.getOne(new QueryWrapper<HealthProfile>().lambda()
                .eq(HealthProfile::getUserId, userId));
        if (profile != null) {
            return profile;
        }
        profile = new HealthProfile();
        profile.setProfileCode("HP" + GenUtil.genOrderNo());
        profile.setUserId(userId);
        UserEntity user = iUserService.getById(userId);
        if (user != null) {
            profile.setCommunityId(user.getCommunityId());
        }
        fillIdentityGapsFromUser(profile, user);
        iHealthProfileService.save(profile);
        return profile;
    }

    /**
     * 用个人资料补齐健康档案身份字段（档案为空、无效姓名如手机号时用个人资料回填）。
     */
    private boolean fillIdentityGapsFromUser(HealthProfile profile, UserEntity user) {
        if (profile == null || user == null) {
            return false;
        }
        boolean dirty = false;
        String userName = resolveUserDisplayName(user);
        if (userName != null && shouldReplaceNameWithUser(profile.getName(), user)) {
            profile.setName(userName);
            dirty = true;
        }
        if (profile.getAge() == null && user.getAge() != null && user.getAge() > 0) {
            profile.setAge(user.getAge());
            dirty = true;
        }
        if (StringUtils.isBlank(profile.getGender()) && user.getSex() != null
                && (user.getSex() == 1 || user.getSex() == 2)) {
            profile.setGender(user.getSex() == 2 ? "女" : "男");
            dirty = true;
        }
        if (StringUtils.isBlank(profile.getContactPhone()) && StringUtils.isNotBlank(user.getPhone())) {
            profile.setContactPhone(user.getPhone());
            dirty = true;
        }
        return dirty;
    }

    private boolean shouldReplaceNameWithUser(String profileName, UserEntity user) {
        if (resolveUserDisplayName(user) == null) {
            return false;
        }
        return StringUtils.isBlank(profileName) || isPhoneLikeName(profileName, user.getPhone());
    }

    /** 个人资料中可用于档案的姓名（非空且非手机号） */
    private String resolveUserDisplayName(UserEntity user) {
        if (user == null) {
            return null;
        }
        String name = StringUtils.trimToEmpty(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
        if (StringUtils.isBlank(name) || isPhoneLikeName(name, user.getPhone())) {
            return null;
        }
        return name;
    }

    private boolean isPhoneLikeName(String name, String phone) {
        if (StringUtils.isBlank(name)) {
            return false;
        }
        String trimmed = name.trim();
        if (StringUtils.isNotBlank(phone) && trimmed.equals(phone.trim())) {
            return true;
        }
        return trimmed.matches("^1[3-9]\\d{9}$");
    }

    private HealthProfileVo toProfileVo(HealthProfile profile, UserEntity user) {
        HealthProfileVo vo = new HealthProfileVo();
        BeanUtils.copyProperties(profile, vo);
        vo.setPhone(profile.getContactPhone());
        if (user != null) {
            vo.setAvatar(user.getAvatar());
            vo.setUserPhone(user.getPhone());
            String userName = resolveUserDisplayName(user);
            if (userName != null && shouldReplaceNameWithUser(vo.getName(), user)) {
                vo.setName(userName);
            } else if (StringUtils.isBlank(vo.getName()) && userName != null) {
                vo.setName(userName);
            }
            if (vo.getAge() == null && user.getAge() != null && user.getAge() > 0) {
                vo.setAge(user.getAge());
            }
            if (StringUtils.isBlank(vo.getGender()) && user.getSex() != null
                    && (user.getSex() == 1 || user.getSex() == 2)) {
                vo.setGender(user.getSex() == 2 ? "女" : "男");
            }
            if (StringUtils.isBlank(vo.getPhone()) && StringUtils.isNotBlank(user.getPhone())) {
                vo.setPhone(user.getPhone());
            }
        }
        if (StringUtils.isNotBlank(profile.getChronicDiseases())) {
            vo.setDiseases(JSON.parseArray(profile.getChronicDiseases(), String.class));
        }
        return vo;
    }

    private HealthRecordVo toRecordVo(HealthRecord r) {
        HealthRecordVo vo = new HealthRecordVo();
        BeanUtils.copyProperties(r, vo);
        vo.setRecordTime(r.getRecordTime() != null ? r.getRecordTime().format(DT_FMT) : null);
        return vo;
    }

    private AlertRuleVo toAlertRuleVo(AlertRule r) {
        AlertRuleVo vo = new AlertRuleVo();
        BeanUtils.copyProperties(r, vo);
        return vo;
    }

    private void validateRecordInput(String metricType, HealthRecordAddBo bo) {
        if ("blood_pressure".equals(metricType)) {
            if (bo.getSystolic() == null || bo.getDiastolic() == null) {
                throw new BizException("血压需填写收缩压和舒张压");
            }
        } else if (bo.getValue() == null) {
            throw new BizException("请填写测量数值");
        }
    }

    private String resolveUnit(String metricType) {
        switch (metricType) {
            case "blood_pressure": return "mmHg";
            case "blood_sugar": return "mmol/L";
            case "heart_rate": return "bpm";
            case "sleep": return "小时";
            default: return "";
        }
    }

    private LocalDateTime parseRecordTime(String time) {
        if (StringUtils.isBlank(time)) {
            return LocalDateTime.now();
        }
        String trimmed = time.trim();
        try {
            if (trimmed.length() == 10) {
                return LocalDate.parse(trimmed, DATE_FMT).atStartOfDay();
            }
            if (trimmed.length() == 16) {
                // yyyy-MM-dd HH:mm（前端默认格式）
                return LocalDateTime.parse(trimmed + ":00", DT_FMT);
            }
            return LocalDateTime.parse(trimmed, DT_FMT);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    private LocalDateTime parseDateStart(String date) {
        if (StringUtils.isBlank(date)) {
            return LocalDate.now().minusDays(6).atStartOfDay();
        }
        return LocalDate.parse(date, DATE_FMT).atStartOfDay();
    }

    private LocalDateTime parseDateEnd(String date) {
        if (StringUtils.isBlank(date)) {
            return LocalDateTime.now();
        }
        return LocalDate.parse(date, DATE_FMT).atTime(23, 59, 59);
    }
}
