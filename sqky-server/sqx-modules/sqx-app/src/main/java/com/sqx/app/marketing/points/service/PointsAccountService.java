package com.sqx.app.marketing.points.service;

/**
 * 用户积分账户变更（统一写流水）
 */
public interface PointsAccountService {

    /** 来源：订单确认收货赠送 */
    String SOURCE_ORDER_CONFIRM = "order_confirm";
    /** 来源：订单售后退款扣回积分 */
    String SOURCE_ORDER_REFUND = "order_refund";
    /** 来源：志愿服务完成 */
    String SOURCE_VOLUNTEER_COMPLETE = "volunteer_complete";
    /** 来源：积分商城兑换消耗 */
    String SOURCE_EXCHANGE = "exchange";
    /** 来源：系统/后台调整 */
    String SOURCE_ADMIN_ADJUST = "admin_adjust";

    /**
     * 变更积分并写入流水（同 sourceType+sourceId 幂等）
     *
     * @param changePoints 正数增加，负数扣减
     * @return 实际变动值；幂等跳过时返回 0
     */
    int changePoints(Long userId, int changePoints, String sourceType, String sourceId, String title, String remark);
}
