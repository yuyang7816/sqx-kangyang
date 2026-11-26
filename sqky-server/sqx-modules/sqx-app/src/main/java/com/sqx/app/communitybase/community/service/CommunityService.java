package com.sqx.app.communitybase.community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitybase.community.domain.bo.CommunityInfoBo;
import com.sqx.app.communitybase.community.domain.bo.CommunityPageBo;
import com.sqx.app.communitybase.community.domain.bo.CommunitySaveBo;
import com.sqx.app.communitybase.community.domain.bo.CommunityUpdateBo;
import com.sqx.app.communitybase.community.domain.vo.CommunityVo;

import java.util.List;

public interface CommunityService {

    void saveInfo(CommunitySaveBo bo);

    IPage<CommunityVo> pageInfo(CommunityPageBo bo);

    CommunityVo info(CommunityInfoBo bo);

    void updateInfo(CommunityUpdateBo bo);

    void delete(CommunityInfoBo bo);

    List<CommunityVo> listEnabled();

    /**
     * 启用社区列表；传入用户经纬度时计算距离并按距离升序
     */
    List<CommunityVo> listEnabled(Double userLatitude, Double userLongitude);

    CommunityVo infoWithDistance(CommunityInfoBo bo, Double userLatitude, Double userLongitude);
}
