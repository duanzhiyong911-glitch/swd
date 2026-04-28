package com.swd.ljdw.pay.constant;

public enum PayType {
    /**
     * 微信支付
     */
    WXPay("wxPay"),
    /**
     * 支付宝
     */
    AliPay("aliPay"),
    /**
     * stripe
     */
    STRIPE("stripe"),

    /**
     * 云账户
     */
    CLOUD_ACCOUNT("cloudAccount");

    PayType(String type) {
        this.type = type;
    }

    private final String type;

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return type;
    }
}
