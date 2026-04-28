package com.swd.ljdw.user.constant;

import java.math.BigDecimal;

/**
 * 提现手续费率
 * @author zhangqin
 */
public enum WithdrawalChargeRateEnum {

    // 企业提现手续费率 1%
    ENTERPRISE_CHARGE_RATE(BigDecimal.valueOf(0.01), "1%", BigDecimal.ONE),
    // 个人提现手续费率 9.8%
    PERSONAL_CHARGE_RATE(BigDecimal.valueOf(0.098), "9.8%", BigDecimal.valueOf(9.8));

    private BigDecimal rate;

    private String rateStr;

    private BigDecimal ratePercentage;

    WithdrawalChargeRateEnum(BigDecimal rate, String rateStr, BigDecimal ratePercentage) {
        this.rate = rate;
        this.rateStr = rateStr;
        this.ratePercentage = ratePercentage;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public String getRateStr() {
        return rateStr;
    }

    public void setRateStr(String rateStr) {
        this.rateStr = rateStr;
    }

    public BigDecimal getRatePercentage() {
        return ratePercentage;
    }

    public void setRatePercentage(BigDecimal ratePercentage) {
        this.ratePercentage = ratePercentage;
    }
}
