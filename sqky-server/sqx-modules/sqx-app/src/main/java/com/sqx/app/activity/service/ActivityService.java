package com.sqx.app.activity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.activity.domain.bo.*;
import com.sqx.app.activity.domain.vo.ActivityRegistrationVo;
import com.sqx.app.activity.domain.vo.ActivityVo;
import com.sqx.app.activity.domain.vo.HotActivityVo;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.facade.domain.vo.AppPageVo;

import java.util.List;

public interface ActivityService {

    void saveInfo(ActivitySaveBo bo);

    IPage<ActivityVo> pageInfo(ActivityPageBo bo);

    ActivityVo info(ActivityInfoBo bo);

    void updateInfo(ActivityUpdateBo bo);

    void delete(ActivityInfoBo bo);

    /** 手动结束活动（status=3，必要时将结束时间提前到当前） */
    void endActivity(ActivityInfoBo bo);

    AppPageVo<ActivityVo> appList(String type, String timeRange, Integer page, Integer limit, Long userId, Long communityId);

    ActivityVo appDetail(Long id, Long userId);

    void register(Long activityId, Long userId);

    AppPageVo<ActivityVo> mine(Long userId, Integer page, Integer limit);

    /**
     * 热门活动：未绑定社区返回空；已绑定返回本社区 + 平台级（community_id 为空）
     */
    List<HotActivityVo> hotList(Long communityId);

    /** 本社区正在报名（非已结束、非名额满）的上架活动数 */
    int countRegistering(Long communityId);

    List<DictItemVo> types();

    IPage<ActivityRegistrationVo> registrationPage(ActivityRegistrationPageBo bo);
}
