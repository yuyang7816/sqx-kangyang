package com.sqx.app.marketing.points.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.marketing.points.db.service.IPointsLogService;
import com.sqx.app.marketing.points.domain.entity.PointsLog;
import com.sqx.app.marketing.points.service.PointsAccountService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
public class PointsAccountServiceImpl implements PointsAccountService {

    @Resource
    private IUserService iUserService;
    @Resource
    private IPointsLogService iPointsLogService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int changePoints(Long userId, int changePoints, String sourceType, String sourceId,
                            String title, String remark) {
        if (userId == null || changePoints == 0 || StringUtils.isBlank(sourceType)) {
            return 0;
        }
        String sid = StringUtils.defaultIfBlank(sourceId, "0");
        long exists = iPointsLogService.count(new QueryWrapper<PointsLog>().lambda()
                .eq(PointsLog::getUserId, userId)
                .eq(PointsLog::getSourceType, sourceType)
                .eq(PointsLog::getSourceId, sid));
        if (exists > 0) {
            return 0;
        }

        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        int before = user.getPoints() == null ? 0 : user.getPoints();
        int after = before + changePoints;
        if (after < 0) {
            throw new BizException("积分不足");
        }

        UserEntity update = new UserEntity();
        update.setUserId(userId);
        update.setPoints(after);
        iUserService.updateById(update);

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setChangePoints(changePoints);
        log.setBalanceAfter(after);
        log.setDirection(changePoints > 0 ? 1 : 2);
        log.setSourceType(sourceType);
        log.setSourceId(sid);
        log.setTitle(StringUtils.defaultIfBlank(title, changePoints > 0 ? "积分获得" : "积分消耗"));
        log.setRemark(remark);
        try {
            iPointsLogService.save(log);
        } catch (DuplicateKeyException e) {
            // 并发幂等：唯一键冲突时回滚本次余额变更
            throw new BizException("积分流水已存在，请勿重复提交");
        }
        return changePoints;
    }
}
