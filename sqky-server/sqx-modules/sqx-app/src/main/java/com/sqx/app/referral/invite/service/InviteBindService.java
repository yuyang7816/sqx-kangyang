package com.sqx.app.referral.invite.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.support.ReferralConfigHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 注册时绑定一/二级邀请关系，并写入默认分佣比例。
 */
@Slf4j
@Service
public class InviteBindService {

    private static final BigDecimal DEFAULT_L1 = new BigDecimal("0.10");
    private static final BigDecimal DEFAULT_L2 = new BigDecimal("0.05");

    @Resource
    private IUserService iUserService;
    @Resource
    private ReferralConfigHelper referralConfigHelper;

    /**
     * 解析并写入邀请关系：
     * - 未传邀请码 → 官方邀请码 official_invitation_code
     * - 有邀请码 → inviterCode=一级；若一级还有上级 → superiorInvitationCode=二级
     * - 新用户默认 zhiRate/feiRate 取系统配置
     */
    public void applyInviteBinding(UserEntity userInfo, String rawInviteCode) {
        String inviteCode = StringUtils.trimToNull(rawInviteCode);
        if (inviteCode == null) {
            inviteCode = referralConfigHelper.getString(ReferralConstant.config.OFFICIAL_INVITATION_CODE);
        }

        userInfo.setInviterCode(null);
        userInfo.setSuperiorInvitationCode(null);

        if (StringUtils.isNotBlank(inviteCode)) {
            UserEntity level1 = findByInvitationCode(inviteCode);
            // 即使官方码尚未对应真实用户，也先绑定码值，便于后续对账
            userInfo.setInviterCode(inviteCode);
            if (level1 != null) {
                // 二级 = 一级的直属上级；兼容旧数据仅写在 superiorInvitationCode 的情况
                String level2 = StringUtils.trimToNull(level1.getInviterCode());
                if (level2 == null) {
                    level2 = StringUtils.trimToNull(level1.getSuperiorInvitationCode());
                }
                if (StringUtils.isNotBlank(level2) && !level2.equals(inviteCode)) {
                    userInfo.setSuperiorInvitationCode(level2);
                }
            }
        }

        if (userInfo.getZhiRate() == null) {
            userInfo.setZhiRate(referralConfigHelper.getRate(ReferralConstant.config.FIRST_COMMISSION, DEFAULT_L1));
        }
        if (userInfo.getFeiRate() == null) {
            userInfo.setFeiRate(referralConfigHelper.getRate(ReferralConstant.config.SECOND_COMMISSION, DEFAULT_L2));
        }
        if (userInfo.getInviteMoney() == null) {
            userInfo.setInviteMoney(BigDecimal.ZERO);
        }
    }

    private UserEntity findByInvitationCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        return iUserService.getOne(new QueryWrapper<UserEntity>().lambda()
                .eq(UserEntity::getInvitationCode, code)
                .last("LIMIT 1"));
    }
}
