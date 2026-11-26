package com.sqx.common.sms.provider;

import com.sqx.common.sms.enums.SmsProviderEnum;
import lombok.extern.slf4j.Slf4j;

/**
 * 本地开发短信：仅日志输出，不调用外部网关（验证码仍写入 DB/Redis）
 */
@Slf4j
public class DevSmsProvider implements ISmsProvider {

    @Override
    public String getProviderName() {
        return SmsProviderEnum.DEV.getDesc();
    }

    @Override
    public void sendSms(String phone, String content) {
        log.info("[sms-dev] phone={} content={}", phone, content);
    }
}
