package com.sqx.app.base.appConfig.service.impl;

import com.sqx.app.base.appConfig.domain.bo.SysConfigInfoBO;
import com.sqx.app.base.appConfig.domain.vo.SysConfigVO;
import com.sqx.app.base.appConfig.service.AppConfigService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chengming
 * @since 2025/6/9
 */
@Service
public class AppConfigServiceImpl implements AppConfigService {

    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public SysConfigVO info(SysConfigInfoBO sysConfigInfoBO) {
        String key = sysConfigInfoBO.getKey();
        String configValue = ConfigUtil.getConfigValueOrDefault(key);
        if (StringUtils.isBlank(configValue)) {
            try {
                configValue = iSysConfigService.getConfigValue(key);
            } catch (Exception e) {
                throw new BizException(AppError.CONFIG_NOT_FOUND);
            }
        }
        if (StringUtils.isBlank(configValue)) {
            throw new BizException(AppError.CONFIG_NOT_FOUND);
        }

        SysConfigVO vo = new SysConfigVO();
        vo.setValue(configValue);
        return vo;
    }
}
