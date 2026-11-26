package com.sqx.app.mallcommerce.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城订单
 */
@Data
@TableName("mall_order")
@Schema(description = "商城订单")
public class MallOrder implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单号（业务键，对外 orderId）")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "订单类型：product/mall/canteen/service/groupbuy")
    @TableField("order_type")
    private String orderType;

    @Schema(description = "拼团活动ID")
    @TableField("group_buy_id")
    private Long groupBuyId;

    @Schema(description = "支付业务类型：mall/canteen/service/groupbuy")
    @TableField("business_type")
    private String businessType;

    @Schema(description = "状态：0已取消 1待付款 2待发货 3待收货 4已完成 5待使用")
    private Integer status;

    @Schema(description = "商品合计")
    @TableField("goods_amount")
    private BigDecimal goodsAmount;

    @Schema(description = "运费")
    @TableField("shipping_amount")
    private BigDecimal shippingAmount;

    @Schema(description = "优惠券抵扣")
    @TableField("coupon_amount")
    private BigDecimal couponAmount;

    @Schema(description = "应付总额")
    @TableField("total_amount")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额")
    @TableField("pay_amount")
    private BigDecimal payAmount;

    @Schema(description = "使用的用户券ID")
    @TableField("user_coupon_id")
    private Long userCouponId;

    @Schema(description = "优惠券名称（冗余）")
    @TableField("coupon_name")
    private String couponName;

    @Schema(description = "收货人")
    @TableField("receiver_name")
    private String receiverName;

    @Schema(description = "收货手机")
    @TableField("receiver_phone")
    private String receiverPhone;

    @Schema(description = "收货地址全文")
    @TableField("receiver_address")
    private String receiverAddress;

    @Schema(description = "买家备注")
    private String remark;

    @Schema(description = "支付方式")
    @TableField("pay_method")
    private String payMethod;

    @Schema(description = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("pay_time")
    private LocalDateTime payTime;

    @Schema(description = "第三方支付流水号")
    @TableField("pay_trade_no")
    private String payTradeNo;

    @Schema(description = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("ship_time")
    private LocalDateTime shipTime;

    @Schema(description = "确认收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("confirm_time")
    private LocalDateTime confirmTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
