package com.sqx.app.mallcommerce.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表 VO
 */
@Data
public class OrderListVo {

    @Schema(description = "订单号（对外 orderId）")
    private String orderId;

    @Schema(description = "订单类型")
    private String orderType;

    @Schema(description = "订单状态")
    private Integer status;

    @Schema(description = "订单状态文案")
    private String statusName;

    @Schema(description = "是否可取消（待付款或食堂待使用且未过截止）")
    private Boolean canCancel;

    @Schema(description = "上门服务是否已评价")
    private Boolean reviewed;

    @Schema(description = "应付总额")
    private BigDecimal totalAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "确认收货可获积分")
    private Integer rewardPoints;

    @Schema(description = "下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "订单商品摘要")
    private List<OrderItemBriefVo> items;

    @Data
    public static class OrderItemBriefVo {

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "商品图片")
        private String productImage;

        @Schema(description = "规格文案")
        private String specLabel;

        @Schema(description = "数量")
        private Integer quantity;

        @Schema(description = "单价")
        private BigDecimal price;
    }
}
