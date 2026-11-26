package com.sqx.common.sms;

import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.common.sms.enums.SmsProviderEnum;
import com.sqx.common.sms.provider.ISmsProvider;
import com.sqx.common.sms.factory.SmsFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author chengming
 * @since 2025/6/11
 */
@Component
public class SmsService {

    /**
     * 发送短信
     * @param phone 手机号
     * @param content 内容
     */
    public void sendSms(String phone, String content) {
        String smsProvider = ConfigUtil.getConfigValueOrDefault("sms_platform");
        if (StringUtils.isBlank(smsProvider)) {
            smsProvider = SmsProviderEnum.DEV.getCode();
        }

        ISmsProvider smsService = SmsFactory.getSmsService(smsProvider);
        smsService.sendSms(phone, content);
    }
}
