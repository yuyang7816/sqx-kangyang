package com.sqx.app.marketing.groupbuy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.marketing.groupbuy.domain.bo.*;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyDetailVo;
import com.sqx.app.marketing.groupbuy.domain.vo.GroupBuyListVo;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;

public interface GroupBuyService {

    AppPageVo<GroupBuyListVo> appList(Integer page, Integer limit, Long userId);

    GroupBuyDetailVo appDetail(Long id, Long userId);

    CreateOrderResultVo join(Long userId, GroupJoinBo bo);

    CreateOrderResultVo createOrderFromBo(Long userId, com.sqx.app.mallcommerce.domain.bo.CreateOrderBo bo);

    /** 秒杀下单：校验时段/库存，价格以活动为准 */
    CreateOrderResultVo createSeckillOrderFromBo(Long userId, com.sqx.app.mallcommerce.domain.bo.CreateOrderBo bo);

    void onPaymentSuccess(String orderNo);

    /** 秒杀支付成功：扣减秒杀库存 */
    void onSeckillPaymentSuccess(String orderNo);

    /** 管理端手动解散拼团并退款 */
    void dissolve(GroupBuyInfoBo bo);

    /** 定时：超时未成团自动解散退款 */
    int closeExpiredGroups();

    /** 单场超时关团（供调度走代理事务） */
    void closeOneExpired(Long id);

    void saveInfo(GroupBuySaveBo bo);

    IPage<GroupBuyListVo> adminPage(GroupBuyPageBo bo);

    GroupBuyDetailVo adminInfo(GroupBuyInfoBo bo);

    void updateInfo(GroupBuyUpdateBo bo);

    void delete(GroupBuyInfoBo bo);
}
