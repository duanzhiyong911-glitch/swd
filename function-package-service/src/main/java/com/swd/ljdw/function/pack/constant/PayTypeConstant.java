package com.swd.ljdw.function.pack.constant;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class PayTypeConstant {

    /** 免支付 */
    public static final Integer FREE = 0;
    /** 微信 */
    public static final Integer WX = 1;
    /** 支付宝 */
    public static final Integer ALIPAY = 2;
    /** Stripe */
    public static final Integer STRIPE = 3;
    /** 平台余额 */
    public static final Integer PLATFORM_BALANCE = 4;
    /** paypal */
    public static final Integer PAYPAL = 5;
    /** 用户点卡 */
    public static final Integer USER_POINT = 6;

    @Getter
    @AllArgsConstructor
    public enum PayTypeEnum {
        FREE(0, "免支付"),
        WX(1, "微信支付"),
        ALIPAY(2, "支付宝支付"),
        STRIPE(3, "stripe支付"),
        ACCOUNT_BALANCE(4, "平台账户余额支付"),
        PAYPAL(5, "paypal支付"),
        USER_POINT(6, "用户点卡支付"),
        ;
        /** 支付类型 */
        private final Integer payType;
        /** 描述 */
        private final String describe;

        public static Map<Integer, String> ENUM_MAP;

        static {
            ENUM_MAP = Arrays.stream(values()).collect(Collectors.toMap(PayTypeEnum::getPayType, PayTypeEnum::getDescribe));
        }

        public static String getDescByPayType(Integer payType) {
            return ENUM_MAP.get(payType);
        }
    }

    /**
     * 历史遗留问题，业务平台支付类型与支付中心支付类型不一致，所以需要转换再去调用支付中心
     * B端&C端支付类型：0.免支付 1.微信 2.支付宝 3.Stripe 4.平台账户余额 5.PayPal
     * 支付中心支付类型：0.支付宝 1.微信 2.余额（以前CMP平台的类型，做成支付中心后废弃） 3.Stripe国际支付 4.银行卡 5.PayPal
     */
    @Getter
    @AllArgsConstructor
    public enum PayTypeConvertor {
        WX(1, "1"),
        ALIPAY(2, "0"),
        STRIPE(3, "3"),
        PAYPAL(5, "5"),
        ;
        /** 支付类型 */
        private final Integer payType;
        /** 支付中心对应支付类型 */
        private final String payCenterPayType;

        public static Map<Integer, String> PAY_TYPE_MAP;

        static {
            PAY_TYPE_MAP = Arrays.stream(values()).collect(Collectors.toMap(PayTypeConvertor::getPayType, PayTypeConvertor::getPayCenterPayType));
        }

        public static String getPayCenterPayType(Integer payType) {
            return PAY_TYPE_MAP.get(payType);
        }
    }

}
