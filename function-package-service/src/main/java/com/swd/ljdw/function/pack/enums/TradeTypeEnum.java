package com.swd.ljdw.function.pack.enums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

/**
 * 支付方式
 */
@Getter
@AllArgsConstructor
public enum TradeTypeEnum {
    /**
     * 微信公众号支付或者小程序支付
     */
    JSAPI(1, "JSAPI"),
    /**
     * 微信APP支付
     */
    APP(2, "APP"),
    /**
     * 微信扫码支付
     */
    NATIVE(3, "NATIVE"),
    /**
     * 付款码支付
     */
    MICROPAY(4, "MICROPAY"),
    /**
     * H5支付
     */
    MWEB(5, "MWEB");

    /**
     * 交易类型
     */
    private final Integer tradeType;
    /**
     * 交易类型
     */
    private final String tradeTypeStr;


}
