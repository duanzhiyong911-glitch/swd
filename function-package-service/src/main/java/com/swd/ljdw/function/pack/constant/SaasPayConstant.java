package com.swd.ljdw.function.pack.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
public class SaasPayConstant {

    @Getter
    @AllArgsConstructor
    public enum PayType {
        NO_PAY(0, "免支付"),
        WECHAT(1, "微信"),
        ALIPAY(2, "支付宝"),
        STRIPE(3, "stripe"),
        ACCOUNT_BALANCE(4, "账户余额"),
        PAYPAL(5, "paypal"),
        ;
        /** 支付类型 */
        private final Integer payType;
        /** 描述 */
        private final String description;

        public static String getDescByType(Integer payType) {
            for (PayType value : PayType.values()) {
                if (Objects.equals(payType, value.getPayType())) {
                    return value.getDescription();
                }
            }
            return null;
        }
    }

    @Getter
    @AllArgsConstructor
    public enum CardPayType {
        ONE_YEAR_POINT(0, "一年导入点", 102),
        LIFETIME_POINT(1, "终生导入点", 103),
        ANNUAL_CARD(2, "年卡", 104),
        LIFETIME_CARD(3, "终生卡", 105),
        ;
        /** 支付类型 */
        private final Integer cardPayType;
        /** 描述 */
        private final String description;
        /** 翻译码 */
        private final Integer transCode;

        public static final List<Integer> TRANS_CODE_LIST;
        public static final Map<Integer, Integer> TYPE_TRANS_MAP;

        static {
            TRANS_CODE_LIST = Arrays.stream(values()).map(SaasPayConstant.CardPayType::getTransCode).collect(Collectors.toList());
            TYPE_TRANS_MAP = Arrays.stream(values()).collect(Collectors.toMap(SaasPayConstant.CardPayType::getCardPayType, SaasPayConstant.CardPayType::getTransCode));
        }

        public static String getDescByType(Integer cardPayType) {
            for (CardPayType value : CardPayType.values()) {
                if (Objects.equals(cardPayType, value.getCardPayType())) {
                    return value.getDescription();
                }
            }
            return null;
        }
    }

}
