package com.sqx.app.mallcommerce.enums;

import lombok.Getter;

/**
 * 售后单状态
 */
@Getter
public enum AftersaleStatus {

    APPLYING("applying", "申请中"),
    APPROVED("approved", "已同意"),
    RETURNING("returning", "退货中"),
    REFUNDED("refunded", "已退款"),
    REJECTED("rejected", "已拒绝");

    private final String code;
    private final String desc;

    AftersaleStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AftersaleStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AftersaleStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

    public static String descOf(String code) {
        AftersaleStatus status = fromCode(code);
        return status == null ? "" : status.getDesc();
    }
}
