package com.sqx.app.communitybase.settings.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.appConfig.domain.bo.SysConfigInfoBO;
import com.sqx.app.base.appConfig.service.AppConfigService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.communitybase.settings.db.service.IUserPreferenceService;
import com.sqx.app.communitybase.settings.domain.bo.UserPreferenceUpdateBo;
import com.sqx.app.communitybase.settings.domain.entity.UserPreference;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementItemVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementSummaryVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsVersionVo;
import com.sqx.app.communitybase.settings.domain.vo.UserPreferenceVo;
import com.sqx.app.communitybase.settings.service.SettingsService;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SettingsServiceImpl implements SettingsService {

    private static final Map<String, String> AGREEMENT_KEYS = new HashMap<String, String>() {{
        put("user", "app_user_service_agreement");
        put("privacy", "app_privacy_policy");
    }};

    private static final Map<String, String> AGREEMENT_TITLES = new HashMap<String, String>() {{
        put("user", "用户服务协议");
        put("privacy", "隐私权政策");
    }};

    @Resource
    private AppConfigService appConfigService;
    @Resource
    private IUserPreferenceService iUserPreferenceService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public SettingsAgreementVo getAgreement(String type) {
        String key = AGREEMENT_KEYS.get(type);
        if (key == null) {
            throw new BizException("不支持的协议类型");
        }
        SysConfigEntity config = getConfigEntity(key);
        if (config == null) {
            throw new BizException(AppError.CONFIG_NOT_FOUND);
        }
        SettingsAgreementVo vo = new SettingsAgreementVo();
        vo.setTitle(resolveAgreementTitle(config, AGREEMENT_TITLES.get(type)));
        vo.setContent(config.getParamValue());
        return vo;
    }

    @Override
    public SettingsAgreementSummaryVo getAgreementSummary() {
        SettingsAgreementSummaryVo vo = new SettingsAgreementSummaryVo();
        vo.setPrefix(readConfig("login_agreement_prefix", "我已阅读并同意"));
        vo.setConjunction(readConfig("login_agreement_conj", "和"));
        List<SettingsAgreementItemVo> items = new ArrayList<>();
        for (Map.Entry<String, String> entry : AGREEMENT_KEYS.entrySet()) {
            SysConfigEntity config = getConfigEntity(entry.getValue());
            if (config == null) {
                continue;
            }
            SettingsAgreementItemVo item = new SettingsAgreementItemVo();
            item.setType(entry.getKey());
            item.setTitle(resolveAgreementTitle(config, AGREEMENT_TITLES.get(entry.getKey())));
            items.add(item);
        }
        vo.setItems(items);
        return vo;
    }

    @Override
    public SettingsVersionVo getVersion() {
        SettingsVersionVo vo = new SettingsVersionVo();
        vo.setVersion(readConfig("app_version", "1.0.0"));
        vo.setContactPhone(readConfig("contact_phone", "400-800-8888"));
        return vo;
    }

    @Override
    public UserPreferenceVo getPreference(Long userId) {
        UserPreference pref = iUserPreferenceService.getById(userId);
        if (pref == null) {
            pref = defaultPreference(userId);
        }
        UserPreferenceVo vo = new UserPreferenceVo();
        BeanUtils.copyProperties(pref, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePreference(Long userId, UserPreferenceUpdateBo bo) {
        UserPreference pref = iUserPreferenceService.getById(userId);
        if (pref == null) {
            pref = defaultPreference(userId);
        }
        if (bo.getElderMode() != null) {
            pref.setElderMode(bo.getElderMode());
        }
        if (bo.getFontSize() != null) {
            pref.setFontSize(bo.getFontSize());
        }
        if (bo.getNotifyEnabled() != null) {
            pref.setNotifyEnabled(bo.getNotifyEnabled());
        }
        if (bo.getHealthVisible() != null) {
            pref.setHealthVisible(bo.getHealthVisible());
        }
        if (bo.getLocationEnabled() != null) {
            pref.setLocationEnabled(bo.getLocationEnabled());
        }
        if (bo.getPushEnabled() != null) {
            pref.setPushEnabled(bo.getPushEnabled());
        }
        iUserPreferenceService.saveOrUpdate(pref);
    }

    private UserPreference defaultPreference(Long userId) {
        UserPreference pref = new UserPreference();
        pref.setUserId(userId);
        pref.setElderMode(0);
        pref.setFontSize(1); // 默认「中」
        pref.setNotifyEnabled(1);
        pref.setHealthVisible(1);
        pref.setLocationEnabled(1);
        pref.setPushEnabled(1);
        return pref;
    }

    private String readConfig(String key, String defaultValue) {
        SysConfigInfoBO bo = new SysConfigInfoBO();
        bo.setKey(key);
        try {
            return appConfigService.info(bo).getValue();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private SysConfigEntity getConfigEntity(String key) {
        return iSysConfigService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, key)
                .last("LIMIT 1"));
    }

    private String resolveAgreementTitle(SysConfigEntity config, String fallback) {
        if (config != null && StringUtils.isNotBlank(config.getRemark())
                && !StringUtils.containsAny(config.getRemark(), "HTML", "正文", "纯文本")) {
            return config.getRemark().trim();
        }
        return fallback;
    }
}
