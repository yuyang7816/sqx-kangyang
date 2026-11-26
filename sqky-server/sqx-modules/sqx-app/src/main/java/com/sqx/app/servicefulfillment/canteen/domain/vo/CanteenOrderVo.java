package com.sqx.app.servicefulfillment.canteen.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** 管理端餐饮订单 VO */
@Data
public class CanteenOrderVo {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "所属社区ID")
    private Long communityId;

    @Schema(description = "用餐日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate mealDate;

    @Schema(description = "餐次")
    private String mealType;

    @Schema(description = "履约方式：pickup/delivery")
    private String fulfillType;

    @Schema(description = "菜品摘要")
    private String dishSummary;

    @Schema(description = "菜品明细（含图片）")
    private List<DishItemVo> items;

    @Schema(description = "核销码")
    private String voucherCode;

    @Schema(description = "核销状态")
    private Integer voucherStatus;

    @Schema(description = "订单状态")
    private Integer orderStatus;

    @Schema(description = "订单状态文案")
    private String orderStatusName;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "运费")
    private BigDecimal shippingAmount;

    @Schema(description = "收货人（送餐）")
    private String receiverName;

    @Schema(description = "收货手机（送餐）")
    private String receiverPhone;

    @Schema(description = "收货地址（送餐）")
    private String receiverAddress;

    @Schema(description = "核销时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime verifiedTime;

    @Schema(description = "核销操作人")
    private String verifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Data
    public static class DishItemVo {
        @Schema(description = "菜品名称")
        private String productName;

        @Schema(description = "菜品图片")
        private String productImage;

        @Schema(description = "数量")
        private Integer quantity;

        @Schema(description = "单价")
        private BigDecimal price;
    }
}
