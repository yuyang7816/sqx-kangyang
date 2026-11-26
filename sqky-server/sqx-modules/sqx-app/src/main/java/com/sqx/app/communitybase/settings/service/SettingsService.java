package com.sqx.app.communitybase.settings.service;

import com.sqx.app.communitybase.settings.domain.bo.UserPreferenceUpdateBo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementSummaryVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsAgreementVo;
import com.sqx.app.communitybase.settings.domain.vo.SettingsVersionVo;
import com.sqx.app.communitybase.settings.domain.vo.UserPreferenceVo;

public interface SettingsService {

    SettingsAgreementVo getAgreement(String type);

    SettingsAgreementSummaryVo getAgreementSummary();

    SettingsVersionVo getVersion();

    UserPreferenceVo getPreference(Long userId);

    void updatePreference(Long userId, UserPreferenceUpdateBo bo);
}
