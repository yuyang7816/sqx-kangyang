package com.sqx.app.communitylife.volunteer.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.volunteer.domain.bo.*;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerActivityVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerApplyVo;
import com.sqx.app.communitylife.volunteer.domain.vo.VolunteerStatsVo;
import com.sqx.app.facade.domain.vo.AppPageVo;

public interface VolunteerService {

    VolunteerStatsVo stats(Long userId);

    AppPageVo<VolunteerActivityVo> appActivities(Integer page, Integer limit, Long userId, Long communityId);

    VolunteerActivityVo appDetail(String activityCode, Long userId);

    String apply(VolunteerApplyBo bo, Long userId);

    AppPageVo<VolunteerApplyVo> myRecords(Long userId, Integer page, Integer limit);

    void saveActivity(VolunteerActivitySaveBo bo);

    void updateActivity(VolunteerActivityUpdateBo bo);

    IPage<VolunteerActivityVo> adminActivityPage(VolunteerActivityPageBo bo);

    VolunteerActivityVo adminActivityInfo(VolunteerActivityInfoBo bo);

    void deleteActivity(VolunteerActivityInfoBo bo);

    /** 手动结束志愿活动（status=3，必要时将结束时间提前到当前） */
    void endActivity(VolunteerActivityInfoBo bo);

    IPage<VolunteerApplyVo> adminApplyPage(VolunteerApplyPageBo bo);

    /**
     * 签到开始 / 签退完成（同一核销码）
     * @return 操作结果提示
     */
    String checkin(VolunteerCheckinBo bo);
}
