package com.sqx.app.communitylife.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.communitylife.repair.domain.bo.RepairHandleBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairOrderPageBo;
import com.sqx.app.communitylife.repair.domain.bo.RepairSubmitBo;
import com.sqx.app.communitylife.repair.domain.vo.RepairOrderVo;
import com.sqx.app.facade.domain.vo.AppPageVo;

public interface RepairService {

    String submit(RepairSubmitBo bo, Long userId);

    AppPageVo<RepairOrderVo> appList(Integer status, Integer page, Integer limit, Long userId);

    IPage<RepairOrderVo> adminPage(RepairOrderPageBo bo);

    void handle(RepairHandleBo bo);
}
