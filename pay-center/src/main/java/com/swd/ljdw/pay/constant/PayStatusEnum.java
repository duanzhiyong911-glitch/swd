package com.swd.ljdw.pay.constant;

public enum PayStatusEnum {

    SUCCESS("SUCCESS"),
    FAIL("FAIL");

    private String payStatus;

    PayStatusEnum(String payStatus) {
        this.payStatus = payStatus;
    }

    public String getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(String payStatus) {
        this.payStatus = payStatus;
    }
}
