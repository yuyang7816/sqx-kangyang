package com.sqx.app.servicefulfillment.service.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.servicefulfillment.service.domain.bo.*;
import com.sqx.app.servicefulfillment.service.domain.vo.*;

import java.util.List;

public interface ServiceBookingBizService {

    List<ServiceItemVo> items(Long communityId);

    List<ServiceSlotVo> slots(Long serviceId, String date);

    CreateOrderResultVo book(Long userId, ServiceBookBo bo);

    void accept(ServiceAcceptBo bo);

    void onPaymentSuccess(String orderNo);

    void submitReview(Long userId, ServiceReviewBo bo);

    ServiceReviewVo reviewDetail(Long userId, String orderId);

    /** 订单是否已评价 */
    boolean hasReviewed(String orderNo);

    void saveItem(ServiceItemSaveBo bo);

    void updateItem(ServiceItemUpdateBo bo);

    IPage<ServiceItemAdminVo> adminItemPage(ServiceItemPageBo bo);

    ServiceItemAdminVo adminItemInfo(ServiceItemInfoBo bo);

    void deleteItem(ServiceItemInfoBo bo);

    IPage<ServiceBookingVo> adminBookingPage(ServiceBookingPageBo bo);

    /** 按服务人员汇总评价均分 */
    List<ServiceStaffStatsVo> adminStaffStats();
}
