package com.swd.ljdw.user.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 交易类型：
 * 可用账户：0 收入-分账；1 支出-提现；2 收入-线下分账；3 支出-线下提现；4 支出-提现手续费；5 收入-退汇；6 收入-提现手续费；7 支出-线下分账；
 *          8 收入-提现到账；9 收入-套餐赠送；20 支出-套餐赠送
 * 冻结账户：10 收入-提现冻结；11 收入-提现手续费冻结；12 支出-提现到账解冻；13 支出-提现失败解冻；14 支出-提现到账手续费解冻；
 *          15 支出-提现失败手续费解冻；
 * @author LiuYadai 2023年1月31日15:40:57
 */
@Deprecated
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

    private Integer tradeType;

    private String description;

    private static final Map<Integer, String> TYPE_DESCRIPTION_MAP = new HashMap<>(20);


    TradeTypeEnum(Integer tradeType) {
        this.tradeType = tradeType;
    }
    TradeTypeEnum(Integer tradeType, String description) {
        this.tradeType = tradeType;
        this.description = description;
    }

    static {
        for (TradeTypeEnum tradeTypeEnum : TradeTypeEnum.values()) {
            TYPE_DESCRIPTION_MAP.put(tradeTypeEnum.tradeType, tradeTypeEnum.description);
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public Integer getTradeType() {
        return tradeType;
    }

    public void setTradeType(Integer tradeType) {
        this.tradeType = tradeType;
    }

    public static String getDescByType(Integer tradeType){
        String description = TYPE_DESCRIPTION_MAP.get(tradeType);
        if (description != null) {
            return description;
        }
        return null;
    }
}
