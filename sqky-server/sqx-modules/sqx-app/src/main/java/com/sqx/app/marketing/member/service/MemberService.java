package com.sqx.app.marketing.member.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.marketing.member.domain.bo.MemberLevelInfoBo;
import com.sqx.app.marketing.member.domain.bo.MemberLevelPageBo;
import com.sqx.app.marketing.member.domain.bo.MemberLevelSaveBo;
import com.sqx.app.marketing.member.domain.bo.MemberLevelUpdateBo;
import com.sqx.app.marketing.member.domain.vo.MemberBenefitsVo;
import com.sqx.app.marketing.member.domain.vo.MemberInfoVo;
import com.sqx.app.marketing.member.domain.vo.MemberLevelVo;
import com.sqx.app.mallcommerce.domain.entity.MallOrder;

import java.util.Map;

public interface MemberService {

    Map<String, Object> appInfo(Long userId);

    MemberBenefitsVo appBenefits(Long userId);

    void saveLevel(MemberLevelSaveBo bo);

    IPage<MemberLevelVo> adminLevelPage(MemberLevelPageBo bo);

    MemberLevelVo adminLevelInfo(MemberLevelInfoBo bo);

    void updateLevel(MemberLevelUpdateBo bo);

    void deleteLevel(MemberLevelInfoBo bo);
}
