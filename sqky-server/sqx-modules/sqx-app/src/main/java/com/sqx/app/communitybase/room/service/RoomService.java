package com.sqx.app.communitybase.room.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitybase.room.domain.bo.RoomInfoBo;
import com.sqx.app.communitybase.room.domain.bo.RoomPageBo;
import com.sqx.app.communitybase.room.domain.bo.RoomSaveBo;
import com.sqx.app.communitybase.room.domain.bo.RoomUpdateBo;
import com.sqx.app.communitybase.room.domain.vo.RoomVo;

import java.util.List;

public interface RoomService {

    void saveInfo(RoomSaveBo bo);

    IPage<RoomVo> pageInfo(RoomPageBo bo);

    RoomVo info(RoomInfoBo bo);

    void updateInfo(RoomUpdateBo bo);

    void delete(RoomInfoBo bo);

    List<RoomVo> listByBuilding(Long buildingId);
}
