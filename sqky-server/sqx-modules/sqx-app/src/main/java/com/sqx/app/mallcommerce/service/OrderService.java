package com.sqx.app.mallcommerce.service;

import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.bo.CreateOrderBo;
import com.sqx.app.mallcommerce.domain.bo.OrderShipBo;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.mallcommerce.domain.vo.LogisticsVo;
import com.sqx.app.mallcommerce.domain.vo.OrderDetailVo;
import com.sqx.app.mallcommerce.domain.vo.OrderListVo;

import java.util.Map;

public interface OrderService {

    CreateOrderResultVo create(Long userId, CreateOrderBo bo);

    /**
     * 微信支付。
     * payScene：ma=小程序 / mp=公众号 / h5=浏览器H5 / app=APP；优先于 tradeType。
     * tradeType：兼容旧入参（JSAPI/H5/APP），不再单独用于选 AppId。
     */
    Map<String, Object> wxpay(Long userId, String orderId, String payScene, String tradeType);

    /**
     * 支付宝支付。
     * payScene：h5=手机网站 WAP（返回 payHtml）；app=APP 支付（返回 orderInfo）。
     */
    Map<String, Object> alipay(Long userId, String orderId, String returnUrl, String payScene);

    /** 零钱支付（同步扣款并完成订单） */
    void walletPay(Long userId, String orderId);

    /** 本地联调：模拟支付成功入账（仅 dev） */
    void mockPay(Long userId, String orderId);

    AppPageVo<OrderListVo> list(Long userId, Integer status, Integer page, Integer limit);

    OrderDetailVo detail(Long userId, String orderId);

    void confirm(Long userId, String orderId);

    void cancel(Long userId, String orderId);

    LogisticsVo logistics(Long userId, String orderId);

    void ship(OrderShipBo bo);

    /**
     * 扫描并取消超时未支付的商城/食堂订单（读取 biz_order_timeout，单位分钟）。
     * @return 成功取消条数
     */
    int cancelExpiredUnpaidOrders();

    /** 单笔超时取消（供定时任务逐单事务调用） */
    void cancelOneExpiredUnpaid(Long orderId);
}
