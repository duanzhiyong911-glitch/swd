package com.swd.ljdw.user.util;


import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.user.enums.CurrencyEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.text.NumberFormat;

/**
 * 拼接字符串工具类
 * @author LiuYadai 2022-04-21
 */
@Slf4j
public class SplicingUtils {

    /**
     * 为金额拼接￥和$符号
     * @param money     金额
     * @param currency  币种
     * @return String
     */
    public static String splicingMoneySymbol(String money, String currency) {
        if (money == null) {
            return "";
        }
        // 如果是人民币
        if (CurrencyEnum.CNY.getCurrency().equals(currency)) {
            return "￥" + money;
        } else if (CurrencyEnum.USD.getCurrency().equals(currency)) {
            return "$" + money;
        }
        log.error("无法识别的币种信息！", new BaseException(DetailedErrorType.PARAM_VALUE_ERROR));
        return money;
    }

    /**
     * 为金额拼接￥和$符号
     * @param money     金额
     * @param currency  币种
     * @return String
     */
    public static String splicingMoneySymbol(BigDecimal money, String currency) {
        if (money == null) {
            return "";
        }
        String moneyWithoutGrouping = getPrincipal(money.doubleValue(), 2);
        return splicingMoneySymbol(moneyWithoutGrouping, currency);
    }

    /**
     * 为金额拼接￥和$符号
     * @param money     金额
     * @param currency  币种
     * @return String
     */
    public static String splicingMoneySymbol(Double money, String currency) {
        if (money == null) {
            return "";
        }
        String moneyWithoutGrouping = getPrincipal(money, 2);
        return splicingMoneySymbol(moneyWithoutGrouping, currency);
    }

    /**
     * 设置取消科学计数法，并保留scale位小数
     * @param number    数值
     * @param scale     精度
     * @return  String
     */
    private static String getPrincipal(Double number, Integer scale) {
        NumberFormat nf = NumberFormat.getInstance();
        // 设置保留两位小数
        nf.setMaximumFractionDigits(scale);
        // 取消科学计数法
        nf.setGroupingUsed(false);
        return nf.format(number);
    }

    /**
     * 拼接百分号
     * @param proportion    数字
     * @return  xx.x%
     */
    public static String splicingPercentSign(BigDecimal proportion) {
        return proportion + "%";
    }
}
