package com.sqx.app.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.device.db.service.IDeviceBindingService;
import com.sqx.app.device.db.service.IDeviceModelService;
import com.sqx.app.device.domain.bo.*;
import com.sqx.app.device.domain.entity.DeviceBinding;
import com.sqx.app.device.domain.entity.DeviceModel;
import com.sqx.app.device.domain.vo.*;
import com.sqx.app.device.service.DeviceService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.health.domain.bo.HealthRecordAddBo;
import com.sqx.app.health.domain.entity.AlertEvent;
import com.sqx.app.health.domain.entity.AlertRule;
import com.sqx.app.health.db.service.IAlertEventService;
import com.sqx.app.health.db.service.IAlertRuleService;
import com.sqx.app.health.service.HealthAlertEvaluator;
import com.sqx.app.health.service.HealthMetricThresholds;
import com.sqx.app.health.service.HealthService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl implements DeviceService {

    private static final int BINDING_ACTIVE = 1;
    private static final int BINDING_RELEASED = 2;
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private IDeviceBindingService iDeviceBindingService;
    @Resource
    private IDeviceModelService iDeviceModelService;
    @Resource
    private IAlertEventService iAlertEventService;
    @Resource
    private IAlertRuleService iAlertRuleService;
    @Resource
    private IUserService iUserService;
    @Resource
    private HealthService healthService;

    @Override
    public List<DeviceItemVo> listDevices(Long userId) {
        List<DeviceBinding> list = iDeviceBindingService.list(new QueryWrapper<DeviceBinding>().lambda()
                .eq(DeviceBinding::getUserId, userId)
                .eq(DeviceBinding::getStatus, BINDING_ACTIVE)
                .orderByDesc(DeviceBinding::getCreateTime));
        return list.stream().map(this::toDeviceItem).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindDevice(Long userId, DeviceBindBo bo) {
        if (StringUtils.isBlank(bo.getSn())) {
            throw new BizException("设备SN码不能为空");
        }
        String sn = bo.getSn().trim();
        DeviceBinding occupied = iDeviceBindingService.getOne(new QueryWrapper<DeviceBinding>().lambda()
                .eq(DeviceBinding::getDeviceSn, sn)
                .eq(DeviceBinding::getStatus, BINDING_ACTIVE));
        if (occupied != null && !occupied.getUserId().equals(userId)) {
            throw new BizException("该设备已被其他用户绑定");
        }
        if (occupied != null) {
            throw new BizException("设备已绑定");
        }
        String deviceType = resolveDeviceType(bo.getType());
        DeviceModel model = iDeviceModelService.getOne(new QueryWrapper<DeviceModel>().lambda()
                .eq(DeviceModel::getDeviceType, deviceType)
                .eq(DeviceModel::getStatus, 1)
                .last("LIMIT 1"));
        DeviceBinding binding = new DeviceBinding();
        binding.setBindingCode("DB" + GenUtil.genOrderNo());
        binding.setUserId(userId);
        UserEntity user = iUserService.getById(userId);
        if (user == null || user.getCommunityId() == null) {
            throw new BizException("请先绑定社区后再绑定设备");
        }
        binding.setCommunityId(user.getCommunityId());
        binding.setDeviceSn(sn);
        binding.setDeviceType(deviceType);
        if (model != null) {
            binding.setModelCode(model.getModelCode());
            binding.setModelName(model.getModelName());
            binding.setDeviceName(model.getModelName());
        } else {
            binding.setDeviceName(typeLabel(deviceType));
        }
        binding.setOnlineStatus(1);
        binding.setStatus(BINDING_ACTIVE);
        iDeviceBindingService.save(binding);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindDevice(Long userId, Long deviceId) {
        DeviceBinding binding = iDeviceBindingService.getById(deviceId);
        if (binding == null || !binding.getUserId().equals(userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        binding.setStatus(BINDING_RELEASED);
        binding.setOnlineStatus(0);
        iDeviceBindingService.updateById(binding);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void report(DeviceReportBo bo) {
        if (StringUtils.isBlank(bo.getSn())) {
            throw new BizException("设备SN码不能为空");
        }
        DeviceBinding binding = iDeviceBindingService.getOne(new QueryWrapper<DeviceBinding>().lambda()
                .eq(DeviceBinding::getDeviceSn, bo.getSn().trim())
                .eq(DeviceBinding::getStatus, BINDING_ACTIVE));
        if (binding == null) {
            throw new BizException("设备未绑定");
        }
        String metricType = mapDeviceTypeToMetric(StringUtils.defaultIfBlank(bo.getType(), binding.getDeviceType()));
        HealthRecordAddBo recordBo = new HealthRecordAddBo();
        recordBo.setType(metricType);
        recordBo.setValue(bo.getValue());
        recordBo.setSystolic(bo.getSystolic());
        recordBo.setDiastolic(bo.getDiastolic());
        recordBo.setRecordTime(bo.getRecordTime());
        healthService.addRecord(binding.getUserId(), recordBo, "device", binding.getId());
        binding.setOnlineStatus(1);
        binding.setLastReportTime(LocalDateTime.now());
        binding.setLastMeasureValue(buildMeasureValue(recordBo));
        binding.setLastMeasureStatus(evaluateMeasureStatus(metricType, recordBo));
        iDeviceBindingService.updateById(binding);
    }

    @Override
    public AppPageVo<DeviceAlertVo> alertList(Long userId, Integer page, Integer limit) {
        int pageNum = page == null || page < 1 ? 1 : page;
        long size = limit == null || limit < 1 ? 10L : limit.longValue();
        Page<AlertEvent> p = new Page<>(pageNum, size);
        IPage<AlertEvent> entityPage = iAlertEventService.page(p, new QueryWrapper<AlertEvent>().lambda()
                .eq(AlertEvent::getUserId, userId)
                .orderByDesc(AlertEvent::getCreateTime));
        List<DeviceAlertVo> list = entityPage.getRecords().stream().map(e -> {
            DeviceAlertVo vo = new DeviceAlertVo();
            vo.setId(e.getId());
            vo.setDescription(e.getMessage());
            vo.setTime(e.getCreateTime() != null ? e.getCreateTime().format(DT_FMT) : "");
            return vo;
        }).collect(Collectors.toList());
        return AppPageVo.of(list, entityPage.getTotal(), pageNum, size);
    }

    @Override
    public IPage<DeviceModelVo> modelPage(DeviceModelPageBo bo) {
        Page<DeviceModel> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<DeviceModel> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getModelCode()), DeviceModel::getModelCode, bo.getModelCode())
                .like(StringUtils.isNotBlank(bo.getModelName()), DeviceModel::getModelName, bo.getModelName())
                .eq(StringUtils.isNotBlank(bo.getDeviceType()), DeviceModel::getDeviceType, bo.getDeviceType())
                .eq(bo.getStatus() != null, DeviceModel::getStatus, bo.getStatus())
                .orderByDesc(DeviceModel::getUpdateTime);
        return iDeviceModelService.page(page, qw).convert(this::toModelVo);
    }

    @Override
    public void saveModel(DeviceModelSaveBo bo) {
        if (StringUtils.isBlank(bo.getModelCode())) {
            bo.setModelCode("DM" + GenUtil.genOrderNo());
        }
        long exists = iDeviceModelService.count(new QueryWrapper<DeviceModel>().lambda()
                .eq(DeviceModel::getModelCode, bo.getModelCode()));
        if (exists > 0) {
            throw new BizException("型号编码已存在");
        }
        DeviceModel entity = new DeviceModel();
        BeanUtils.copyProperties(bo, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        iDeviceModelService.save(entity);
    }

    @Override
    public void updateModel(DeviceModelUpdateBo bo) {
        DeviceModel existing = iDeviceModelService.getById(bo.getId());
        if (existing == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        DeviceModel entity = new DeviceModel();
        BeanUtils.copyProperties(bo, entity);
        iDeviceModelService.updateById(entity);
    }

    @Override
    public DeviceModelVo modelInfo(DeviceModelInfoBo bo) {
        DeviceModel entity = iDeviceModelService.getById(bo.getId());
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return toModelVo(entity);
    }

    @Override
    public void deleteModel(DeviceModelInfoBo bo) {
        iDeviceModelService.removeById(bo.getId());
    }

    @Override
    public IPage<DeviceBindingVo> bindingPage(DeviceBindingPageBo bo) {
        Page<DeviceBinding> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<DeviceBinding> qw = new QueryWrapper<>();
        qw.lambda()
                .like(StringUtils.isNotBlank(bo.getBindingCode()), DeviceBinding::getBindingCode, bo.getBindingCode())
                .like(StringUtils.isNotBlank(bo.getDeviceSn()), DeviceBinding::getDeviceSn, bo.getDeviceSn())
                .eq(StringUtils.isNotBlank(bo.getDeviceType()), DeviceBinding::getDeviceType, bo.getDeviceType())
                .eq(bo.getStatus() != null, DeviceBinding::getStatus, bo.getStatus())
                .eq(bo.getCommunityId() != null, DeviceBinding::getCommunityId, bo.getCommunityId())
                .orderByDesc(DeviceBinding::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            UserEntity user = iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                    .eq(UserEntity::getPhone, bo.getUserPhone()));
            if (user == null) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            qw.lambda().eq(DeviceBinding::getUserId, user.getUserId());
        }
        return iDeviceBindingService.page(page, qw).convert(this::toBindingVo);
    }

    private DeviceItemVo toDeviceItem(DeviceBinding b) {
        DeviceItemVo vo = new DeviceItemVo();
        vo.setId(b.getId());
        vo.setName(StringUtils.defaultIfBlank(b.getDeviceName(), typeLabel(b.getDeviceType())));
        vo.setType(mapMetricToDeviceType(b.getDeviceType()));
        vo.setOnline(b.getOnlineStatus() != null && b.getOnlineStatus() == 1);
        vo.setBindTime(b.getCreateTime() != null ? b.getCreateTime().format(DT_FMT) : "");
        vo.setLastMeasureTime(b.getLastReportTime() != null ? b.getLastReportTime().format(DT_FMT) : "暂无");
        vo.setLastMeasureValue(StringUtils.defaultIfBlank(b.getLastMeasureValue(), "--"));
        vo.setLastStatus(StringUtils.defaultIfBlank(b.getLastMeasureStatus(), "normal"));
        return vo;
    }

    private DeviceBindingVo toBindingVo(DeviceBinding b) {
        DeviceBindingVo vo = new DeviceBindingVo();
        BeanUtils.copyProperties(b, vo);
        vo.setCreateTime(b.getCreateTime() != null ? b.getCreateTime().format(DT_FMT) : null);
        vo.setLastReportTime(b.getLastReportTime() != null ? b.getLastReportTime().format(DT_FMT) : null);
        UserEntity user = iUserService.getById(b.getUserId());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
            vo.setUserName(StringUtils.defaultIfBlank(user.getRealName(), user.getUserName()));
        }
        return vo;
    }

    private DeviceModelVo toModelVo(DeviceModel m) {
        DeviceModelVo vo = new DeviceModelVo();
        BeanUtils.copyProperties(m, vo);
        return vo;
    }

    private String resolveDeviceType(String type) {
        if (StringUtils.isBlank(type)) {
            return "blood_pressure";
        }
        if ("wristband".equals(type)) {
            return "wristband";
        }
        return type;
    }

    private String mapDeviceTypeToMetric(String deviceType) {
        if ("wristband".equals(deviceType)) {
            return "heart_rate";
        }
        return deviceType;
    }

    private String mapMetricToDeviceType(String metricOrDeviceType) {
        return metricOrDeviceType;
    }

    private String typeLabel(String type) {
        switch (type) {
            case "blood_sugar": return "血糖仪";
            case "wristband": return "智能手环";
            default: return "血压计";
        }
    }

    private String buildMeasureValue(HealthRecordAddBo bo) {
        if ("blood_pressure".equals(bo.getType())) {
            return bo.getSystolic() + "/" + bo.getDiastolic() + " mmHg";
        }
        return bo.getValue() + "";
    }

    private String evaluateMeasureStatus(String metricType, HealthRecordAddBo bo) {
        List<AlertRule> rules = iAlertRuleService.list(new QueryWrapper<AlertRule>().lambda()
                .eq(AlertRule::getStatus, 1)
                .eq(AlertRule::getMetricType, metricType)
                .orderByAsc(AlertRule::getId));
        if (rules.isEmpty()) {
            rules = HealthMetricThresholds.toAlertRules(HealthMetricThresholds.defaults()).stream()
                    .filter(r -> metricType.equals(r.getMetricType()))
                    .collect(Collectors.toList());
        }
        return HealthAlertEvaluator.evaluateStatus(
                metricType,
                bo.getValue(),
                bo.getSystolic(),
                bo.getDiastolic(),
                rules);
    }
}
