package com.swd.ljdw.device.enums.appToClient;

/**
 * 币种枚举
 * @author LiuYadai 2023年1月29日16:19:37
 */
public enum CurrencyEnum {

    CNY("CNY"),

    USD("USD"),

    ;

    private String currency;

    CurrencyEnum(String currency) {
        this.currency = currency;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
