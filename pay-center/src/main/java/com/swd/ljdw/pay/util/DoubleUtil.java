package com.swd.ljdw.pay.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;

/**
 * @Description double 类型的运算工具类
 * @Author JohnCoding
 * @Since 2020-11-04 15:20:07
 */
public class DoubleUtil {

    private static final DecimalFormat df = new DecimalFormat("0.00");

    // 默认除法运算精度
    private static final Integer DEF_DIV_SCALE = 2;

    /**
     * 提供精确的加法运算。
     *
     * @param value1 被加数
     * @param value2 加数
     * @return 两个参数的和
     */
    public static Double add(Double value1, Double value2) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.add(b2).doubleValue();
    }

    /**
     * 提供精确的乘法运算。
     *
     * @param value1 被乘数
     * @param value2 乘数
     * @return 两个参数的积
     */
    public static Double mul(Double value1, Double value2) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.multiply(b2).doubleValue();
    }

    /**
     * 提供精确的减法运算。
     *
     * @param value1 被减数
     * @param value2 减数
     * @return 两个参数的差
     */
    public static double sub(Double value1, Double value2) {
        BigDecimal b1 = BigDecimal.valueOf(value1);
        BigDecimal b2 = BigDecimal.valueOf(value2);
        return b1.subtract(b2).doubleValue();
    }

    /**
     * 提供（相对）精确的除法运算，当发生除不尽的情况时， 精确到小数点以后10位，以后的数字四舍五入。
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @return 两个参数的商
     */
    public static Double divide(Double dividend, Double divisor) {
        return divide(dividend, divisor, DEF_DIV_SCALE);
    }

    /**
     * 提供（相对）精确的除法运算。 当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入。
     *
     * @param dividend 被除数
     * @param divisor  除数
     * @param scale    表示表示需要精确到小数点以后几位。
     * @return 两个参数的商
     */
    public static Double divide(Double dividend, Double divisor, Integer scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b1 = BigDecimal.valueOf(dividend);
        BigDecimal b2 = BigDecimal.valueOf(divisor);
        return b1.divide(b2, scale, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 提供指定数值的（精确）小数位四舍五入处理。
     *
     * @param value 需要四舍五入的数字
     * @param scale 小数点后保留几位
     * @return 四舍五入后的结果
     */
    public static Double round(Double value, int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("The scale must be a positive integer or zero");
        }
        BigDecimal b = BigDecimal.valueOf(value);
        BigDecimal one = new BigDecimal("1");
        return b.divide(one, scale, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 保留两位小数向上取整
     *
     * @param value1
     * @return
     */
    public static Double keepTwoDecimalPlacesAndRoundUp(Double value1) {
        BigDecimal bg = BigDecimal.valueOf(value1);
        double f1 = bg.setScale(2, BigDecimal.ROUND_CEILING).doubleValue();
        return f1;
    }


    /**
     * 保留两位小数向下取整
     *
     * @param value1
     * @return
     */
    public static Double keepTwoDecimalPlacesroundDown(Double value1) {
        BigDecimal bg = BigDecimal.valueOf(value1);
        double f1 = bg.setScale(2, BigDecimal.ROUND_FLOOR).doubleValue();
        return f1;
    }


    /**
     * 去掉符号
     *
     * @param value
     * @return
     */
    public static Double clearSymbol(Double value) {
        if (value > 0) {
            return value;
        }
        return Double.parseDouble(String.valueOf(value).substring(1));
    }

    /**
     * list所有的数据相加
     *
     * @param value
     * @return
     */
    public static Double add(List<Double> value) {
        Double result = 0d;
        for (Double aDouble : value) {
            result = add(result, aDouble);
        }
        return result;
    }


    public static String doubleToString(Double value) {
        return df.format(value);
    }


    public static void main(String[] args) {
        Double a = 71373954.05;

        System.out.println(doubleToString(null));
//        System.out.println(String.valueOf(i).substring(1));

    }
}
