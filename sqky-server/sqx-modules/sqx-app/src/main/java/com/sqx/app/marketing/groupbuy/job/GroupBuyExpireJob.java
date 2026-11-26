package com.sqx.app.marketing.groupbuy.job;

import com.sqx.app.marketing.groupbuy.service.GroupBuyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 拼团超时未成团自动解散退款
 */
@Slf4j
@Component
public class GroupBuyExpireJob {

    @Resource
    private GroupBuyService groupBuyService;

    /** 每 5 分钟扫描一次 */
    @Scheduled(fixedDelay = 300_000L, initialDelay = 60_000L)
    public void closeExpired() {
        try {
            int n = groupBuyService.closeExpiredGroups();
            if (n > 0) {
                log.info("拼团超时关团完成，处理活动数={}", n);
            }
        } catch (Exception e) {
            log.error("拼团超时关团任务失败", e);
        }
    }
}
