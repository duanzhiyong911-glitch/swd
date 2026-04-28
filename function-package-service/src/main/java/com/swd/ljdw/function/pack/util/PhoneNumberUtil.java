package com.swd.ljdw.function.pack.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 手机号码校验
 * 
 * @author Leon 2018年3月6日 上午10:56:16
 */
public class PhoneNumberUtil {

	/**
	 * 手机号码校验
	 * @param phone
	 * @return
	 */
	public static boolean checkPhoneNumber(String phone) {
		String regex = "^\\d{8,20}$";
		Pattern p = Pattern.compile(regex);
		Matcher m = p.matcher(phone);
		boolean isMatch = m.matches();
		if (isMatch) {
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * 检查是否是手机号码或者固话(兼容-)
	 * @param phone
	 * @return
	 */
	public static boolean checkPhone(String phone){
		 Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");  
	        return pattern.matcher(phone.replace("-", "")).matches();
	}
	
	public static void main(String[] args) {
		System.out.println(checkPhone("134357a92203"));
	}

}
