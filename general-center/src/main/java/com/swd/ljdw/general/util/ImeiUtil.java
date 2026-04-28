package com.swd.ljdw.general.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Imei工具类
 * @author Leon
 * 2017年8月21日 下午3:02:25
 */
public class ImeiUtil {
	
	/**判断是否是Imei号*/
	public static Boolean isImei(String imei){
		if(StringUtils.isEmpty(imei) || imei.length()!=15){
			return false;
		}
		
		Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(imei);
        if( !isNum.matches() ){
            return false;
        }
		
		return true;
	}
	
	public static void main(String[] args){
		System.out.println(isImei("866358a01691634"));
	}

}
