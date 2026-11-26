package com.sqx.app.mallcommerce.enums;

import lombok.Getter;

/**
 * 商城订单状态
 */
@Getter
public enum OrderStatus {

    CANCELLED(0, "已取消"),
    PENDING_PAY(1, "待付款"),
    PENDING_SHIP(2, "待发货"),
    PENDING_RECEIVE(3, "待收货"),
    COMPLETED(4, "已完成"),
    PENDING_USE(5, "待使用");

    private final int code;
    private final String desc;

    OrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    public static String descOf(Integer code) {
        OrderStatus status = fromCode(code);
        return status == null ? "" : status.getDesc();
    }
}
