package com.swd.ljdw.function.pack.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NumberUtils {
	static DecimalFormat df = new DecimalFormat("#.00");
	static{
		df.setMaximumFractionDigits(2);
		df.setGroupingSize(0);
		df.setRoundingMode(RoundingMode.FLOOR);
	}

	/** 格式化(不需要四舍五入)
	 * @param value
	 * @return float
	 */
	public static String round(Number value) {
		return df.format(value);
	}
	
	public static String numFormat(Double doubleVale, int fractionLen) {
		return String.format("%."+fractionLen+"f", doubleVale);
	}
	
	/**判断是否是数字*/
	public static boolean isNumericzidai(String str) {
		//有问题
        Pattern pattern = Pattern.compile("-?[0-9]+.?[0-9]+");
        Matcher isNum = pattern.matcher(str);
        if (!isNum.matches()) {
            return false;
        }
        return true;
    }

	/**
	 * 是否是数字
	 * @param str
	 * @return
	 */
	public static boolean isInteger(String str){
		Pattern pattern = Pattern.compile("-?[0-9]*");
		Matcher isNum = pattern.matcher(str);
		if( !isNum.matches() ){
			return false;
		}
		return true;
	}
	
	public static void main(String[] args){
		System.out.println(String.format("%.2f", 50D));
		System.out.println(numFormat(50D,2));

		System.out.println(isInteger("2"));
		System.out.println(isNumericzidai("-s"));
	}

	public static int changeY2F(double price) {
		DecimalFormat df = new DecimalFormat("#.00");
		price = Double.parseDouble(df.format(price));
		return mul(price,100d).intValue();
	}

	public static Double mul(Double value1, Double value2) {
		BigDecimal b1 = BigDecimal.valueOf(value1);
		BigDecimal b2 = BigDecimal.valueOf(value2);
		return b1.multiply(b2).doubleValue();
	}
}
