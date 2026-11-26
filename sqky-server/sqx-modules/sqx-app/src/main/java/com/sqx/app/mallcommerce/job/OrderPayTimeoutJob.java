package com.sqx.app.mallcommerce.job;

import com.sqx.app.mallcommerce.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 商城/食堂待支付订单超时自动取消（读取 sys_config.biz_order_timeout）
 */
@Slf4j
@Component
public class OrderPayTimeoutJob {

    @Resource
    private OrderService orderService;

    /** 每分钟扫描一次 */
    @Scheduled(fixedDelay = 60_000L, initialDelay = 45_000L)
    public void cancelExpiredUnpaid() {
        try {
            int n = orderService.cancelExpiredUnpaidOrders();
            if (n > 0) {
                log.info("待支付订单超时取消完成，处理数={}", n);
            }
        } catch (Exception e) {
            log.error("待支付订单超时取消任务失败", e);
        }
    }
}
