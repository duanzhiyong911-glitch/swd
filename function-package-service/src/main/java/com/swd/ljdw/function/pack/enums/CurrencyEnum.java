package com.swd.ljdw.function.pack.enums;


import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;

/**
 * 币种枚举
 * @author LiuYadai 2023年1月29日16:19:37
 */

public enum CurrencyEnum {
    // 人民币
    CNY("CNY", "￥"),
    // 美元
    USD("USD", "＄");

    private String currency;

    private String symbol;

    CurrencyEnum(String currency, String symbol){
        this.currency = currency;
        this.symbol = symbol;
    }


    public String getCurrency() {
        return currency;
    }

    public String getSymbol(){
        return symbol;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setSymbol(String symbol){
        this.symbol = symbol;
    }

    public static String getSymbolByCurrency(String currency){
        for (CurrencyEnum currencyEnum : CurrencyEnum.values()){
            if (currencyEnum.getCurrency().equals(currency)) {
                return currencyEnum.getSymbol();
            }
        }
        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
    }
}
