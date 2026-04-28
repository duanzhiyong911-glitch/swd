package com.swd.ljdw.user.enums;

import cn.hutool.core.text.CharSequenceUtil;

/**
 * 币种枚举
 * @author LiuYadai 2023年1月29日16:19:37
 */
@Deprecated
public enum CurrencyEnum {
    // 人民币
    CNY("CNY", "￥"),
    // 美元
    USD("USD", "＄"),
    ;

    private String currency;

    private String symbol;

    CurrencyEnum(String currency) {
        this.currency = currency;
    }

    CurrencyEnum(String currency, String symbol) {
        this.currency = currency;
        this.symbol = symbol;
    }

    public String getCurrency() {
        return currency;
    }


    public void setCurrency(String currency) {
        this.currency = currency;
    }
    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public static String getSymbolByCurrency(String currency){
        if (CharSequenceUtil.isBlank(currency)){
            return null;
        }
        for (CurrencyEnum value : CurrencyEnum.values()) {
            if (value.getCurrency().equals(currency)){
                return value.getSymbol();
            }
        }
        return null;
    }
}
