package com.sqx.app.facade.service;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.facade.domain.vo.DistributionEarnItemVo;
import com.sqx.app.facade.domain.vo.DistributionEarningsSummaryVo;
import com.sqx.app.facade.domain.vo.DistributionInfoVo;
import com.sqx.app.facade.domain.vo.DistributionOrderVo;
import com.sqx.app.facade.domain.vo.DistributionTeamMemberVo;
import com.sqx.app.facade.domain.vo.DistributionTeamSummaryVo;

import java.util.Map;

public interface DistributionFacadeService {

    DistributionInfoVo info(Long userId);

    AppPageVo<DistributionOrderVo> orders(Long userId, Integer page, Integer limit);

    Map<String, String> qrcode(Long userId);

    DistributionTeamSummaryVo teamSummary(Long userId);

    AppPageVo<DistributionTeamMemberVo> teamMembers(Long userId, Integer level, Integer page, Integer limit);

    DistributionEarningsSummaryVo earningsSummary(Long userId);

    AppPageVo<DistributionEarnItemVo> earnings(Long userId, Integer level, Integer page, Integer limit);
}
