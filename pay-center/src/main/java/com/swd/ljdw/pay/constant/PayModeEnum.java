package com.swd.ljdw.pay.constant;

public enum PayModeEnum {

    WX_NATIVE("WX_NATIVE"),

    WX_JSAPI("WX_JSAPI"),
    WX_APP("WX_APP"),
    ZFB("ZFB"),
    STRIPE("STRIER")
    ;


    private  String payMode;


    PayModeEnum(String payMode) {
        this.payMode = payMode;
    }

    public String getPayMode() {
        return payMode;
    }

    public void setPayMode(String payMode) {
        this.payMode = payMode;
    }
}
