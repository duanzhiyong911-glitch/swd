package com.swd.ljdw.protocol.util;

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
        Pattern pattern = Pattern.compile("-?[0-9]+.?[0-9]+");
        Matcher isNum = pattern.matcher(str);
        if (!isNum.matches()) {
            return false;
        }
        return true;
    }
	
	public static String addZeroForNum(Integer value, int len) {
	    return String.format("%0"+len+"d", value);
	}
	
	public static String addZeroForNum(Long value, int len) {
	    return String.format("%0"+len+"d", value);
	}

	public static void main(String[] args) {
		System.out.println(addZeroForNum(22L, 4));
		System.out.println(String.format("%04d", 33));
	}
}
