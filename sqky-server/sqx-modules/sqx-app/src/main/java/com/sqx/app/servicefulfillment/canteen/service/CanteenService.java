package com.sqx.app.servicefulfillment.canteen.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.app.mallcommerce.domain.vo.CreateOrderResultVo;
import com.sqx.app.servicefulfillment.canteen.domain.bo.*;
import com.sqx.app.servicefulfillment.canteen.domain.vo.*;
import com.sqx.app.servicefulfillment.domain.vo.OrderVoucherVo;

public interface CanteenService {

    AppPageVo<CanteenDishListVo> menu(String date, String meal, String category, Integer page, Integer pageSize, Long communityId);

    CanteenDishDetailVo dishDetail(Long id, Long userId);

    CreateOrderResultVo createOrder(Long userId, CanteenOrderBo bo);

    /** 当前用户绑定社区的食堂送餐费 */
    CanteenDeliveryConfigVo deliveryConfig(Long userId);

    void verify(CanteenVerifyBo bo);

    /** 送餐订单确认送达 */
    void confirmDelivered(CanteenDeliverBo bo);

    void onPaymentSuccess(String orderNo);

    OrderVoucherVo buildVoucher(String orderNo);

    /** 查询食堂履约方式：pickup / delivery */
    String resolveFulfillType(String orderNo);

    /** 校验食堂待使用订单是否可取消（抛 BizException） */
    void assertCancellable(String orderNo);

    /** 是否可取消（不抛异常） */
    boolean canCancel(String orderNo);

    /** 标记核销码作废（取消后） */
    void markCancelled(String orderNo);

    void saveDish(CanteenDishSaveBo bo);

    void updateDish(CanteenDishUpdateBo bo);

    IPage<CanteenDishVo> adminDishPage(CanteenDishPageBo bo);

    CanteenDishVo adminDishInfo(CanteenDishInfoBo bo);

    void deleteDish(CanteenDishInfoBo bo);

    IPage<CanteenOrderVo> adminOrderPage(CanteenOrderPageBo bo);

    void saveDailyMenu(CanteenDailyMenuSaveBo bo);

    void updateDailyMenu(CanteenDailyMenuUpdateBo bo);

    void deleteDailyMenu(CanteenDailyMenuInfoBo bo);

    IPage<CanteenDailyMenuVo> adminDailyMenuPage(CanteenDailyMenuPageBo bo);
}
