package com.sqx.app.mallcommerce.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 创建订单 BO
 */
@Data
public class CreateOrderBo {

    @Schema(description = "订单类型：product/mall/canteen/service/groupbuy/seckill")
    private String type;

    @Schema(description = "收货地址ID")
    private Long addressId;

    @Schema(description = "用户优惠券ID")
    private Long couponId;

    @Schema(description = "买家备注")
    private String remark;

    @Schema(description = "直接下单商品明细")
    private List<OrderLineBo> items;

    @Schema(description = "购物车项ID列表")
    private List<Long> cartIds;

    @Schema(description = "用餐日期（食堂）")
    private String mealDate;

    @Schema(description = "餐次（食堂）")
    private String mealType;

    @Schema(description = "食堂履约方式：pickup取餐 / delivery送餐")
    private String fulfillType;

    @Schema(description = "食堂菜品明细")
    private List<CanteenDishLineBo> dishItems;

    @Schema(description = "服务项目ID（上门）")
    private Long serviceId;

    @Schema(description = "服务时段ID（上门）")
    private Long slotId;

    @Schema(description = "预约日期（上门）")
    private String bookDate;

    @Schema(description = "拼团/秒杀活动ID")
    private Long groupId;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Data
    public static class CanteenDishLineBo {
        private Long dishId;
        private Integer quantity;
        private Integer qty;

        public Integer effectiveQty() {
            if (qty != null && qty > 0) {
                return qty;
            }
            return quantity == null || quantity < 1 ? 1 : quantity;
        }
    }

    @Data
    public static class OrderLineBo {

        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "SKU ID")
        private Long skuId;

        @Schema(description = "数量（uniapp 字段 qty）")
        private Integer qty;

        @Schema(description = "数量（uniapp 字段 quantity）")
        private Integer quantity;

        /** 兼容 qty / quantity 两种入参 */
        public Integer effectiveQty() {
            if (qty != null && qty > 0) {
                return qty;
            }
            return quantity;
        }
    }
}
