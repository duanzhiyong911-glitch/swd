package com.swd.ljdw.function.pack.enums;

/**
 * @author zhangqin
 */

public enum OrderStatusEnum {
    // 已完成
    COMPLETED(1, "已完成"),
    // 待支付
    PENDING(2, "待支付"),
    // 已取消
    CANCELLED(3, "已取消");

    private final int code;
    private final String description;

    OrderStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static String getDescriptionByCode(int code) {
        for (OrderStatusEnum orderStatusEnum : OrderStatusEnum.values()) {
            if (orderStatusEnum.getCode() == code) {
                return orderStatusEnum.getDescription();
            }
        }
        return null;
    }
}

