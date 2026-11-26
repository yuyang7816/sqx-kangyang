package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.mallcommerce.pay.OrderPayNotifyService;
import com.sqx.common.pay.notify.IPayNotifyBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chengming
 * @since 2025/4/21
 *
 * 回调业务
 */
@Slf4j
@Service
public class PayNotifyBusinessServiceImpl implements IPayNotifyBusinessService {

    @Resource
    private OrderPayNotifyService orderPayNotifyService;

    @Override
    public void onPaymentSuccess(String channel, String outTradeNo, String tradeNo) {
        log.info("进入回调成功业务, outTradeNo={}", outTradeNo);
        orderPayNotifyService.handlePaymentSuccess(channel, outTradeNo, tradeNo);
    }

    @Override
    public void onPaymentFailed(String channel, String outTradeNo, String tradeNo) {
        log.info("进入回调失败业务, outTradeNo={}", outTradeNo);
        orderPayNotifyService.handlePaymentFailed(channel, outTradeNo, tradeNo);
    }
}
