package com.swd.ljdw.commons.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author zcone
 */
public class AccountConstant {

    /** 币种，CNY：人民币 */
    public static final String CURRENCY_CNY = "CNY";
    /** 币种，USD：美元 */
    public static final String CURRENCY_USD = "USD";

    /** 账号状态，0：可用 */
    public static final Integer ACCOUNT_STATUS_ENABLE = 0;
    /** 账号状态，1：不可用 */
    public static final Integer ACCOUNT_STATUS_DISABLE = 1;

    /** 账号类型，1：冻结 */
    public static final Integer ACCOUNT_TYPE_FROZEN = 1;
    /** 账号类型，2：可用 */
    public static final Integer ACCOUNT_TYPE_AVAILABLE = 2;

    /** 加号 */
    public static final String PLUS = "+";
    /** 减号 */
    public static final String MINUS = "-";

    @Getter
    @AllArgsConstructor
    public enum CurrencyEnum {
        CNY("CNY", "人民币", "￥"),
        USD("USD", "美元", "$"),
        ;
        /** 币种 */
        private final String currency;
        /** 币种描述 */
        private final String description;
        /** 币种符号 */
        private final String symbol;

        public static String getDescByType(String currency) {
            for (CurrencyEnum currencySymbolEnum : CurrencyEnum.values()) {
                if (Objects.equals(currency, currencySymbolEnum.getCurrency())) {
                    return currencySymbolEnum.getDescription();
                }
            }
            return null;
        }
        public static String getSymbolByType(String currency) {
            for (CurrencyEnum currencySymbolEnum : CurrencyEnum.values()) {
                if (Objects.equals(currency, currencySymbolEnum.getCurrency())) {
                    return currencySymbolEnum.getSymbol();
                }
            }
            return null;
        }
    }

    @Getter
    @AllArgsConstructor
    public enum TradeTypeEnum {

        /** 可用账户 */
        //  收入-分账
        PROFIT_SHARING(0,"收入-分账"),
        //  支出-提现
        WITHDRAW(1,"支出-提现"),
        // 收入-线下分账
        OFFLINE_PROFIT_SHARING(2, "收入-线下分账"),
        // 支出-线下提现
        OFFLINE_WITHDRAW(3, "支出-线下提现"),
        // 支出-提现手续费
        WITHDRAW_COMMISSION(4, "支出-提现手续费"),
        // 收入-退汇
        RETURN_REMITTANCE(5, "收入-退汇"),
        // 收入-提现手续费
        SERVICE_CHARGE(6, "收入-提现手续费"),
        // 支出-线下分账
        OUT_OFFLINE_PROFIT_SHARING(7, "支出-线下分账"),
        // 8：收入-提现到账
        WITHDRAW_IN_ACCOUNT(8, "收入-提现到账"),
        // 收入-套餐赠送
        IN_GIVE_PACKAGE(9,"收入-套餐赠送"),
        // 支出-套餐赠送
        OUT_GIVE_PACKAGE(20, "支出-套餐赠送"),
        // 补差额
        IN_TAX_DIFF(21, "收入-补差额(税)"),

        OUT_TAX_DIFF(22, "支出-补差额(税)"),
        IN_RECHARGE(28, "收入-余额充值"),

        /** 支出-设备导入 */
        OUT_DEVICE_IMPORT(23, "支出-设备导入"),
        /** 支出-版本续订 */
        OUT_VERSION_RENEW(24, "支出-版本续订"),
        /** 支出-版本续订（含SIM卡续费） */
        OUT_VERSION_RENEW_INCLUDE_SIM_CARD_RENEW(25, "支出-版本续订（含SIM卡续费）"),
        /** 支出-版本升级 */
        OUT_VERSION_UPGRADE(26, "支出-版本升级"),
        /** 支出-SIM卡续费 */
        OUT_SIM_CARD_RENEW(27, "支出-SIM卡续费"),

        /** 冻结账户 */
        // 收入-提现冻结
        WITHDRAW_FREEZE(10, "收入-提现冻结"),
        // 收入-提现手续费冻结
        WITHDRAW_COMMISSION_FREEZE(11, "收入-提现手续费冻结"),
        // 支出-提现到账解冻
        WITHDRAW_SUCCEED_UNFREEZING(12, "支出-提现到账解冻"),
        // 支出-提现失败解冻
        WITHDRAW_FAIL_UNFREEZING(13, "支出-提现失败解冻"),
        // 支出-提现到账手续费解冻
        WITHDRAW_COMMISSION_SUCCEED_UNFREEZING(14, "支出-提现到账手续费解冻"),
        // 支出-提现失败手续费解冻
        WITHDRAWAL_FAILURE_FEE_UNFROZEN(15, "支出-提现失败手续费解冻"),
        // 收入-分账冻结
        PROFIT_SHARING_FREEZE(16, "收入-分账冻结"),
        // 支出-分账解冻
        PROFIT_SHARING_UNFROZEN(17, "支出-分账解冻"),

        // 冻结补差额
        IN_TAX_DIFF_FREEZE(18, "收入-冻结补差额(税)"),

        OUT_TAX_DIFF_FREEZE(19, "支出-解冻补差额(税)"),

        ;
        /** 交易类型 */
        private final Integer tradeType;
        /** 交易类型描述 */
        private final String description;

        /** 查询只需要查可用余额交易类型 */
        public static List<Integer> QUERY_INOUT_TYPE_LIST = new ArrayList<>();

        static {
            QUERY_INOUT_TYPE_LIST.add(TradeTypeEnum.PROFIT_SHARING.tradeType);
            QUERY_INOUT_TYPE_LIST.add(TradeTypeEnum.OUT_DEVICE_IMPORT.tradeType);
            QUERY_INOUT_TYPE_LIST.add(TradeTypeEnum.OUT_VERSION_RENEW.tradeType);
            QUERY_INOUT_TYPE_LIST.add(TradeTypeEnum.OUT_VERSION_RENEW_INCLUDE_SIM_CARD_RENEW.tradeType);
            QUERY_INOUT_TYPE_LIST.add(TradeTypeEnum.OUT_VERSION_UPGRADE.tradeType);
            QUERY_INOUT_TYPE_LIST.add(TradeTypeEnum.OUT_SIM_CARD_RENEW.tradeType);
        }

        public static String getDescByType(Integer tradeType) {
            for (TradeTypeEnum tradeTypeEnum : TradeTypeEnum.values()) {
                if (Objects.equals(tradeType, tradeTypeEnum.getTradeType())) {
                    return tradeTypeEnum.getDescription();
                }
            }
            return null;
        }
    }


    /**
     * 账户收入类型：0-收入，1-支出
     */
    @Getter
    @AllArgsConstructor
    public enum InoutTypeEnum {
        /**
         * 收入
         */
        IN(0, "收入", "+"),
        /**
         * 支出
         */
        OUT(1, "支出", "-"),
        ;

        /** 收支类型 */
        private final Integer inoutType;
        /** 描述 */
        private final String description;
        /** 收支符号 */
        private final String symbol;

        public static String getDescByType(Integer inoutType) {
            for (InoutTypeEnum value : InoutTypeEnum.values()) {
                if (value.inoutType.equals(inoutType)) {
                    return value.getDescription();
                }
            }
            return null;
        }

        public static String getSymbolByType(Integer inoutType) {
            for (InoutTypeEnum value : InoutTypeEnum.values()) {
                if (value.inoutType.equals(inoutType)) {
                    return value.getSymbol();
                }
            }
            return null;
        }
    }

}
