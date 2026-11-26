package com.sqx.app.messagehub.service.impl;

import com.sqx.app.base.notification.core.enums.NotificationChannel;
import com.sqx.app.base.notification.core.model.NotificationRequest;
import com.sqx.app.base.notification.core.service.INotificationService;
import com.sqx.app.messagehub.service.NotificationTemplateService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 消息模板推送实现（站内信渠道）
 */
@Service
public class NotificationTemplateServiceImpl implements NotificationTemplateService {

    @Resource
    private INotificationService notificationService;

    @Async
    @Override
    public void sendRealnameAuditResult(Long userId, Integer auditStatus, String rejectReason) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("realname");
        request.setTitle("实名认证审核结果");
        if (auditStatus != null && auditStatus == 2) {
            request.setContent("您的实名认证已通过，可使用支付、发布等功能。");
        } else {
            request.setContent("您的实名认证未通过，原因：" + rejectReason);
        }
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendActivityRegisterSuccess(Long userId, Long activityId, String activityTitle) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("activity");
        request.setDataId(activityId);
        request.setTitle("活动报名成功");
        request.setContent("您已成功报名「" + activityTitle + "」活动");
        request.setUrl("/pages/activity/detail?id=" + activityId);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendOrderShipped(Long userId, String orderNo) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setTitle("订单已发货");
        request.setContent("您的订单「" + orderNo + "」已发货，请注意查收。");
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendOrderPaid(Long userId, String orderNo, String payAmount) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("order_paid");
        request.setTitle("订单支付成功");
        request.setContent("您的订单「" + orderNo + "」已支付成功" +
                (org.apache.commons.lang3.StringUtils.isNotBlank(payAmount) ? "，实付 ¥" + payAmount : "") + "。");
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendOrderCompleted(Long userId, String orderNo) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("order_completed");
        request.setTitle("订单交易完成");
        request.setContent("您的订单「" + orderNo + "」已确认收货，交易完成。欢迎评价或申请售后。");
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendAftersaleAuditResult(Long userId, Long aftersaleId, String aftersaleNo, String orderNo,
                                         boolean approved, String remark) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("aftersale_audit");
        request.setTitle(approved ? "售后申请已通过" : "售后申请未通过");
        if (approved) {
            request.setContent("您的售后单「" + aftersaleNo + "」已通过审核，请按指引完成后续步骤。");
        } else {
            request.setContent("您的售后单「" + aftersaleNo + "」未通过审核"
                    + (org.apache.commons.lang3.StringUtils.isNotBlank(remark) ? "，原因：" + remark : "") + "。");
        }
        request.setUrl("/pages/aftersale/progress?id=" + aftersaleId);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendAftersaleRefunded(Long userId, Long aftersaleId, String aftersaleNo, String orderNo,
                                     String refundAmount) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("aftersale_refund");
        request.setTitle("退款已完成");
        request.setContent("您的售后单「" + aftersaleNo + "」退款已完成"
                + (org.apache.commons.lang3.StringUtils.isNotBlank(refundAmount) ? "，退款 ¥" + refundAmount : "")
                + "，款项将原路返回。");
        request.setUrl("/pages/aftersale/progress?id=" + aftersaleId);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendHealthAlert(Long userId, Long eventId, String message, String metricType) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("health");
        request.setDataId(eventId);
        request.setTitle("健康预警");
        request.setContent(message);
        request.setUrl("/pages/health/data?tab=" + metricType);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendRelativeBindRequest(Long targetUserId, Long bindingId, String applicantName) {
        // 已取消家属绑定相关站内信
    }

    @Async
    @Override
    public void sendRelativeBindResult(Long applicantUserId, Long bindingId, boolean accepted, String targetName) {
        // 已取消家属绑定相关站内信
    }

    @Async
    @Override
    public void sendConsultationResult(Long userId, Long consultId, String conclusion) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("consultation");
        request.setDataId(consultId);
        request.setTitle("AI问诊结果");
        request.setContent("您的问诊已完成：" + conclusion);
        request.setUrl("/pages/consultation/result?id=" + consultId);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendConsultationBooked(Long userId, Long consultId, String doctorName, String slotLabel) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("consultation");
        request.setDataId(consultId);
        request.setTitle("医生预约成功");
        request.setContent("您已成功预约 " + doctorName + "，时段：" + slotLabel);
        request.setUrl(consultId != null ? "/pages/consultation/result?id=" + consultId : "/pages/consultation/doctor");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendConsultationLeaveReschedule(Long userId, Long consultId, String doctorName,
                                                String slotLabel, String reason) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("consultation");
        request.setBizType("consultation_leave");
        request.setDataId(consultId);
        request.setTitle("医生停诊，请重新预约");
        request.setContent(doctorName + " 因「" + reason + "」停诊，您原预约时段 "
                + slotLabel + " 已取消，请重新选择医生与时段。");
        request.setUrl("/pages/consultation/doctor");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendNeighborAuditResult(Long userId, String postCode, String title, boolean approved, String remark) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("activity");
        request.setBizType("neighbor_audit");
        request.setTitle(approved ? "邻里信息审核通过" : "邻里信息审核未通过");
        request.setContent(approved
                ? "您发布的「" + title + "」已通过审核，Neighbors 可浏览联系。"
                : "您发布的「" + title + "」未通过审核，原因：" + remark);
        request.setUrl("/pages/neighbor/detail?postCode=" + postCode);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendNeighborChatMessage(Long receiverUserId, String postCode, String postTitle,
                                        String senderName, String contentPreview) {
        if (receiverUserId == null || org.apache.commons.lang3.StringUtils.isBlank(postCode)) {
            return;
        }
        String peer = org.apache.commons.lang3.StringUtils.defaultIfBlank(senderName, "邻居");
        String title = org.apache.commons.lang3.StringUtils.defaultIfBlank(postTitle, "邻里信息");
        String preview = org.apache.commons.lang3.StringUtils.abbreviate(
                org.apache.commons.lang3.StringUtils.defaultString(contentPreview), 40);
        NotificationRequest request = new NotificationRequest();
        request.setUserId(receiverUserId);
        request.setType(2);
        request.setMsgCategory("activity");
        request.setBizType("neighbor_chat");
        request.setTitle(peer + " 发来邻里咨询");
        request.setContent("关于「" + title + "」：" + preview);
        try {
            String name = java.net.URLEncoder.encode(peer, "UTF-8");
            String t = java.net.URLEncoder.encode(title, "UTF-8");
            String code = java.net.URLEncoder.encode(postCode, "UTF-8");
            request.setUrl("/pages/neighbor/chat?neighborId=" + code + "&name=" + name + "&title=" + t);
        } catch (Exception e) {
            request.setUrl("/pages/neighbor/chat?neighborId=" + postCode);
        }
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendRepairStatusUpdate(Long userId, String orderNo, Integer status, String remark) {
        String statusLabel;
        if (status != null && status == 2) {
            statusLabel = "处理中";
        } else if (status != null && status == 3) {
            statusLabel = "已完成";
        } else {
            statusLabel = "待处理";
        }
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("system");
        request.setBizType("repair");
        request.setTitle("报修进度更新");
        request.setContent("您的报修单「" + orderNo + "」状态已更新为：" + statusLabel
                + (org.apache.commons.lang3.StringUtils.isNotBlank(remark) ? "，备注：" + remark : ""));
        request.setUrl("/pages/repair/list");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendVolunteerApplySuccess(Long userId, String activityCode, String title, String checkinCode) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("activity");
        request.setBizType("volunteer");
        request.setTitle("志愿活动报名成功");
        request.setContent("您已成功报名「" + title + "」，签到核销码：" + checkinCode);
        request.setUrl("/pages/volunteer/detail?activityCode=" + activityCode);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendVolunteerCheckinSuccess(Long userId, String activityCode, String title) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("activity");
        request.setBizType("volunteer_checkin");
        request.setTitle("志愿活动已开始");
        request.setContent("您已签到「" + title + "」，服务进行中，结束后请工作人员签退核销。");
        request.setUrl("/pages/volunteer/mylist");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendVolunteerCheckoutSuccess(Long userId, String activityCode, String title, String serviceHours, int points) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("activity");
        request.setBizType("volunteer_checkout");
        request.setTitle("志愿活动已完成");
        request.setContent("「" + title + "」已签退完成，计入时长 "
                + serviceHours + " 小时，获得积分 " + points + "。");
        request.setUrl("/pages/volunteer/mylist");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendJobApplySuccess(Long userId, String jobCode, String jobTitle) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("system");
        request.setBizType("job_apply");
        request.setTitle("岗位投递成功");
        request.setContent("您已成功投递岗位「" + jobTitle + "」，请等待招聘方联系。");
        request.setUrl("/pages/job/detail?jobCode=" + jobCode);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendCanteenPaid(Long userId, String orderNo, String voucherCode, String dishSummary) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("canteen");
        request.setTitle("食堂订餐支付成功");
        boolean delivery = "送餐上门".equals(voucherCode);
        if (delivery) {
            request.setContent("您的食堂订单「" + dishSummary + "」已支付，食堂将为您送餐上门");
            request.setUrl("/pages/order/detail?orderId=" + orderNo);
        } else {
            request.setContent("您的食堂订单「" + dishSummary + "」已支付，取餐核销码：" + voucherCode);
            request.setUrl("/pages/order/voucher?orderId=" + orderNo);
        }
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendCanteenVerified(Long userId, String orderNo, String voucherCode) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("canteen_verify");
        boolean delivery = orderNo != null && orderNo.equals(voucherCode);
        request.setTitle(delivery ? "送餐已送达" : "取餐核销成功");
        request.setContent(delivery
                ? "您的食堂送餐订单已送达完成"
                : "您的食堂订单已核销完成，核销码：" + voucherCode);
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendCanteenCancelled(Long userId, String orderNo) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("canteen_cancel");
        request.setTitle("食堂订单已取消");
        request.setContent("您的食堂订单 " + orderNo + " 已取消，退款将原路返回。");
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendServicePaid(Long userId, String orderNo, String serviceName, String slotLabel) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("service");
        request.setTitle("上门服务预约成功");
        request.setContent("您已成功预约「" + serviceName + "」，时段：" + slotLabel + "，请等待派单。");
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendServiceDispatched(Long userId, String orderNo, String serviceName, String staffName, String slotLabel) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("service_dispatch");
        request.setTitle("服务人员已派单");
        request.setContent("您的「" + serviceName + "」已指派 " + staffName + "，时段：" + slotLabel);
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendGroupBuyFailed(Long userId, String orderNo, String activityName) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("groupbuy_fail");
        request.setTitle("拼团失败已退款");
        request.setContent("您参与的「" + activityName + "」未成团，订单 " + orderNo + " 已发起退款，款项将原路返回。");
        request.setUrl("/pages/order/detail?orderId=" + orderNo);
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendPointsExchangeSuccess(Long userId, String exchangeNo, String productName, String pickupCode) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("order");
        request.setBizType("points_exchange");
        request.setTitle("积分兑换成功");
        request.setContent("您已成功兑换「" + productName + "」，核销码：" + pickupCode);
        request.setUrl("/pages/points/records");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }

    @Async
    @Override
    public void sendWithdrawResult(Long userId, Long withdrawId, boolean success, String amount, String reason) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setType(2);
        request.setMsgCategory("system");
        request.setBizType("withdraw");
        request.setDataId(withdrawId);
        request.setTitle(success ? "提现成功" : "提现未通过");
        request.setContent(success
                ? "您的提现申请（¥" + amount + "）已打款成功，请注意查收。"
                : "您的提现申请（¥" + amount + "）未通过，原因：" + reason + "，金额已退回账户。");
        request.setUrl("/pages/distribution/withdraw");
        notificationService.send(request, NotificationChannel.INSTATION.code());
    }
}
