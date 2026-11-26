package com.sqx.app.mallcommerce.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情 VO
 */
@Data
public class OrderDetailVo {

    @Schema(description = "订单号（对外 orderId）")
    private String orderId;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "订单状态文案")
    private String statusName;

    @Schema(description = "是否可取消")
    private Boolean canCancel;

    @Schema(description = "上门服务是否已评价")
    private Boolean reviewed;

    @Schema(description = "商品合计")
    private BigDecimal goodsAmount;

    @Schema(description = "运费")
    private BigDecimal shippingAmount;

    @Schema(description = "优惠券抵扣")
    private BigDecimal couponAmount;

    @Schema(description = "应付总额")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "确认收货可获积分（按实付金额×积分比例）")
    private Integer rewardPoints;

    @Schema(description = "优惠券名称")
    private String couponName;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货手机")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    @Schema(description = "买家备注")
    private String remark;

    @Schema(description = "支付方式")
    private String payMethod;

    @Schema(description = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @Schema(description = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;

    @Schema(description = "确认收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime confirmTime;

    @Schema(description = "下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "订单明细")
    private List<OrderItemVo> items;

    @Schema(description = "凭证/核销码（食堂取餐等）")
    private com.sqx.app.servicefulfillment.domain.vo.OrderVoucherVo voucher;

    @Schema(description = "食堂履约方式：pickup取餐 / delivery送餐")
    private String canteenFulfillType;

    @Data
    public static class OrderItemVo {

        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "商品图片")
        private String productImage;

        @Schema(description = "规格文案")
        private String specLabel;

        @Schema(description = "成交单价")
        private BigDecimal price;

        @Schema(description = "数量")
        private Integer quantity;

        @Schema(description = "小计")
        private BigDecimal subtotal;
    }
}
