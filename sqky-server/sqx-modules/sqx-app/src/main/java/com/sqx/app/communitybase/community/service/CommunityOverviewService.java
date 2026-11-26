package com.sqx.app.communitybase.community.service;

import com.sqx.app.communitybase.community.domain.vo.CommunityOverviewVo;

/** 社区 Tab 聚合服务 */
public interface CommunityOverviewService {

    /**
     * 社区 Tab 聚合数据
     *
     * @param userId      当前用户 ID（未登录传 null）
     * @param communityId 绑定社区 ID（可选）
     */
    CommunityOverviewVo overview(Long userId, Long communityId);
}
