package com.sqx.app.health.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.health.domain.bo.*;
import com.sqx.app.health.domain.vo.*;

import java.util.List;

/** 健康档案与数据服务 */
public interface HealthService {

    HealthProfileVo getProfile(Long userId);

    void saveProfile(Long userId, HealthProfileSaveBo bo);

    IPage<HealthProfileVo> adminProfilePage(HealthProfilePageBo bo);

    HealthProfileVo adminProfileInfo(HealthProfileInfoBo bo);

    List<RelativeVo> listRelatives(Long userId);

    /** 待我确认的家属绑定请求（当前用户为被绑定人） */
    List<RelativeVo> listPendingRelativeRequests(Long userId);

    void bindRelative(Long userId, String phone);

    void confirmRelative(Long userId, Long requestId, boolean accept);

    void unbindRelative(Long userId, Long targetUserId);

    RelativeHealthVo relativeDetail(Long userId, Long targetUserId);

    HealthDataVo healthData(Long viewerId, String type, String range, Long targetUserId);

    HealthDetailVo healthDetail(Long userId, String type, String startDate, String endDate);

    HealthRecordVo addRecord(Long userId, HealthRecordAddBo bo, String source, Long deviceBindingId);

    IPage<AlertRuleVo> alertRulePage(AlertRulePageBo bo);

    void saveAlertRule(AlertRuleSaveBo bo);

    void updateAlertRule(AlertRuleUpdateBo bo);

    AlertRuleVo alertRuleInfo(AlertRuleInfoBo bo);

    void deleteAlertRule(AlertRuleInfoBo bo);

    IPage<AlertEventVo> alertEventPage(AlertEventPageBo bo);

    IPage<HealthRecordAdminVo> adminRecordPage(HealthRecordPageBo bo);

    IPage<RelativeBindingVo> relativeBindingPage(RelativeBindingPageBo bo);
}
