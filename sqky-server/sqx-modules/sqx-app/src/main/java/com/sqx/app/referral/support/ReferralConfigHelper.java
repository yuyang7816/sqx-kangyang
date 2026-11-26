package com.sqx.app.referral.support;

import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 分销配置读取：优先 Redis，未命中时回落 DB（ISysConfigService），避免刚执行 SQL 未重启时读不到。
 */
@Component
public class ReferralConfigHelper {

    @Resource
    private ISysConfigService iSysConfigService;

    public String getString(String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        try {
            return StringUtils.trimToNull(iSysConfigService.getConfigValue(key));
        } catch (Exception e) {
            return null;
        }
    }

    public BigDecimal getRate(String key, BigDecimal fallback) {
        String raw = getString(key);
        if (StringUtils.isBlank(raw)) {
            return fallback;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception e) {
            return fallback;
        }
    }
}
