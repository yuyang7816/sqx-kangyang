package com.sqx.app.messagehub.service;

/**
 * 消息模板推送服务（各业务模块统一调用）
 */
public interface NotificationTemplateService {

    /** 实名认证审核结果通知 */
    void sendRealnameAuditResult(Long userId, Integer auditStatus, String rejectReason);

    /** 活动报名成功通知 */
    void sendActivityRegisterSuccess(Long userId, Long activityId, String activityTitle);

    /** 订单发货通知 */
    void sendOrderShipped(Long userId, String orderNo);

    /** 订单支付成功通知（商城/拼团等） */
    void sendOrderPaid(Long userId, String orderNo, String payAmount);

    /** 订单确认收货/交易完成通知 */
    void sendOrderCompleted(Long userId, String orderNo);

    /** 售后审核结果通知 */
    void sendAftersaleAuditResult(Long userId, Long aftersaleId, String aftersaleNo, String orderNo,
                                boolean approved, String remark);

    /** 售后退款完成通知 */
    void sendAftersaleRefunded(Long userId, Long aftersaleId, String aftersaleNo, String orderNo,
                             String refundAmount);

    /** 健康预警通知 */
    void sendHealthAlert(Long userId, Long eventId, String message, String metricType);

    /** 家属绑定请求通知（发给被绑定人） */
    void sendRelativeBindRequest(Long targetUserId, Long bindingId, String applicantName);

    /** 家属绑定结果通知（发给申请人） */
    void sendRelativeBindResult(Long applicantUserId, Long bindingId, boolean accepted, String targetName);

    /** AI 问诊诊断完成通知 */
    void sendConsultationResult(Long userId, Long consultId, String conclusion);

    /** 医生预约成功通知 */
    void sendConsultationBooked(Long userId, Long consultId, String doctorName, String slotLabel);

    /** 医生停诊，提醒患者改约 */
    void sendConsultationLeaveReschedule(Long userId, Long consultId, String doctorName, String slotLabel, String reason);

    /** 邻里信息审核结果通知 */
    void sendNeighborAuditResult(Long userId, String postCode, String title, boolean approved, String remark);

    /** 邻里咨询新消息通知（发给接收方） */
    void sendNeighborChatMessage(Long receiverUserId, String postCode, String postTitle,
                                 String senderName, String contentPreview);

    /** 报修工单进度通知 */
    void sendRepairStatusUpdate(Long userId, String orderNo, Integer status, String remark);

    /** 志愿活动报名成功通知 */
    void sendVolunteerApplySuccess(Long userId, String activityCode, String title, String checkinCode);

    /** 志愿活动签到成功通知（开始服务） */
    void sendVolunteerCheckinSuccess(Long userId, String activityCode, String title);

    /** 志愿活动签退完成通知（记时长+积分） */
    void sendVolunteerCheckoutSuccess(Long userId, String activityCode, String title, String serviceHours, int points);

    /** 岗位投递成功通知 */
    void sendJobApplySuccess(Long userId, String jobCode, String jobTitle);

    /** 食堂订餐支付成功通知 */
    void sendCanteenPaid(Long userId, String orderNo, String voucherCode, String dishSummary);

    /** 食堂备餐核销成功通知 */
    void sendCanteenVerified(Long userId, String orderNo, String voucherCode);

    /** 食堂订餐取消退款通知 */
    void sendCanteenCancelled(Long userId, String orderNo);

    /** 上门服务支付成功通知 */
    void sendServicePaid(Long userId, String orderNo, String serviceName, String slotLabel);

    /** 上门服务派单通知 */
    void sendServiceDispatched(Long userId, String orderNo, String serviceName, String staffName, String slotLabel);

    /** 拼团失败（未成团）退款通知 */
    void sendGroupBuyFailed(Long userId, String orderNo, String activityName);

    /** 积分兑换成功通知 */
    void sendPointsExchangeSuccess(Long userId, String exchangeNo, String productName, String pickupCode);

    /** 提现审核结果通知 */
    void sendWithdrawResult(Long userId, Long withdrawId, boolean success, String amount, String reason);
}
