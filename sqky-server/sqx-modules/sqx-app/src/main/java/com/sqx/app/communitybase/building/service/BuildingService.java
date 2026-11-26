package com.sqx.app.communitybase.building.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitybase.building.domain.bo.BuildingInfoBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingPageBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingSaveBo;
import com.sqx.app.communitybase.building.domain.bo.BuildingUpdateBo;
import com.sqx.app.communitybase.building.domain.vo.BuildingVo;

import java.util.List;

public interface BuildingService {

    void saveInfo(BuildingSaveBo bo);

    IPage<BuildingVo> pageInfo(BuildingPageBo bo);

    BuildingVo info(BuildingInfoBo bo);

    void updateInfo(BuildingUpdateBo bo);

    void delete(BuildingInfoBo bo);

    List<BuildingVo> listByCommunity(Long communityId);
}
