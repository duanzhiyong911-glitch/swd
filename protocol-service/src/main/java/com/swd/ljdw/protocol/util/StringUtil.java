package com.swd.ljdw.protocol.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串实体类
 * @author Leon
 * 2014-4-11 上午11:42:24
 */
public class StringUtil {

	private static final int INDEX_START = 0;
	
	/**分解字符串(整形)*/
	public static List<Integer> getIntegerList(String param){
		if(param==null||"".equals(param)){
			return new ArrayList<>();
		}
		
		String[] params=param.split(",");
		List<Integer> resultList=new ArrayList<Integer>();
		for(String par:params){
			resultList.add(Integer.parseInt(par));
		}
		
		return resultList;
	}
	
	/**分解字符串(Long)*/
	public static List<Long> getLongList(String param){
		if(param==null||"".equals(param)){
			return new ArrayList<>();
		}
		
		String[] params=param.split(",");
		List<Long> resultList=new ArrayList<Long>();
		for(String parm:params){
			resultList.add(Long.parseLong(parm));
		}
		
		return resultList;
	}
	
	/**构造字符串*/
	public static String getListString(List<Integer> ids){
		if(ids==null){
			return null;
		}
		
		StringBuffer result=new StringBuffer();
		
		for(int i=0,length=ids.size();i<length;i++){
			result.append(ids.get(i));
			
			if(i!=(length-1)){
				result.append(",");
			}
		}
		
		return result.toString();
	}
	
	/**构造字符串*/
	public static String getLongListString(List<Long> ids){
		StringBuffer result=new StringBuffer();
		
		for(int i=0,length=ids.size();i<length;i++){
			result.append(ids.get(i));
			
			if(i!=(length-1)&&length>1){
				result.append(",");
			}
		}
		
		return result.toString();
	}
	
	/**构造字符串*/
	public static String getListStringLong(List<Long> ids){
		StringBuffer result=new StringBuffer();
		
		for(int i=0,length=ids.size();i<length;i++){
			result.append(ids.get(i));
			
			if(i!=(length-1)){
				result.append(",");
			}
		}
		
		return result.toString();
	}
	
	/**构造字符串*/
	public static String getArrayListString(List<String> paramList){
		StringBuffer result=new StringBuffer();
		
		for(int i=0,length=paramList.size();i<length;i++){
			result.append("'"+paramList.get(i)+"'");
			
			if(i!=(length-1)){
				result.append(",");
			}
		}
		
		return result.toString();
	}
	
	/**构造HTTP字符串*/
	public static String getArrayListStringHttp(List<String> paramList){
		StringBuffer result=new StringBuffer();
		
		for(int i=0,length=paramList.size();i<length;i++){
			result.append(paramList.get(i));
			
			if(i!=(length-1)){
				result.append(",");
			}
		}
		
		return result.toString();
	}
	
	/**分解字符串（double）*/
	public static List<Double> getDoubleList(String param){
		String[] params=param.split(",");
		List<Double> resultList=new ArrayList<Double>();
		for(String par:params){
			resultList.add(Double.parseDouble(par));
		}
		
		return resultList;
	}

	// 生成指定长度的随机字符串
	public static String generateRandomString(int length) {
		// 定义随机字符串的字符集
		String characters = "abcdefghijklmnopqrstuvwxyz";

		// 使用Random类生成随机数
		Random random = new Random();

		// 使用StringBuilder来构建随机字符串
		StringBuilder randomStringBuilder = new StringBuilder(length);

		for (int i = 0; i < length; i++) {
			// 从字符集中随机选取字符并追加到StringBuilder中
			char randomChar = characters.charAt(random.nextInt(characters.length()));
			randomStringBuilder.append(randomChar);
		}

		return randomStringBuilder.toString();
	}
	
	/**
	 * 获取六位随机数
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static String getAuthCode() {
		String str = "0123456789";
		Random random = new Random();
		StringBuffer sb = new StringBuffer();
		@SuppressWarnings("rawtypes")
		List list = new ArrayList();
		while (sb.length() < 6) {
			int number = random.nextInt(10);
			if (sb.length() > 0 && !"0".equals(sb.substring(0, 1))) {
				int n = 0;
				for (int i = 0; i < list.size(); i++) {
					if (!((Object) number).equals(list.get(i))) {
						n++;
					}
				}
				if (n == sb.length()) {
					sb.append(str.charAt(number));
					list.add(number);
				}
			} else {
				if (!"0".equals(String.valueOf(str.charAt(number)))
						&& sb.length() == 0) {
					sb.append(str.charAt(number));
					list.add(number);
				}
			}
		}
		
		return sb.toString();
	}
	
	/**
	 * 判断字符串是否为数字
	 * @param str
	 * @return
	 */
	public static boolean isNumeric(String str){ 
	    Pattern pattern = Pattern.compile("[0-9]*"); 
	    return pattern.matcher(str).matches();    
	 } 
	
	/**
	 * 判断是不是手机号码
	 * @param mobiles
	 * @return
	 */
	public static boolean isMobileNO(String mobiles){  
		Pattern p = Pattern.compile("^((13[0-9])|(15[^4,\\D])|(18[0-9]))\\d{8}$");  
		Matcher m = p.matcher(mobiles);  
		return m.matches();  
	}  
	
	/**获取uuid*/
	public static String getUUID(){
		return UUID.randomUUID().toString();
	}

	public static String getUUIDWithoutDash() {
		return getUUID().replaceAll("-", "");
	}
	
    public static boolean isBlank(String str) {
        int strLen;
        if (str == null || (strLen = str.length()) == 0) {
            return true;
        }
        for (int i = 0; i < strLen; i++) {
            if ((Character.isWhitespace(str.charAt(i)) == false)) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }
    
    public static boolean isEmpty(String str) {
        return str == null || str.length() == 0;
    }

    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
	
	public static String parseTimeString(String str) {
		String[] strings = str.split("-");
		StringBuffer buffer = new StringBuffer();
		for (int i = 0; i < strings.length; i = i + 2) {
			buffer.append(suppleString(Integer.parseInt(strings[i], 16) + "") + ":"
					+ suppleString(Integer.parseInt(strings[i + 1]) + "") + ";");
		}
		return buffer.toString();
	}

	public static String suppleString(String str) {
		StringBuffer buffer = new StringBuffer();
		if (str.length() == 1) {
			buffer.append("0" + str);
			return buffer.toString();
		} else {
			return str;
		}

	}

	/**
	 * 获取子字符串或者抛出异常
	 * @param msg 字符串
	 * @param beginIndex 开始下标
	 * @return 子字符串
	 */
	public static String getSubStringOrThrow(String msg, int beginIndex) {
		return getSubStringOrThrow(msg, beginIndex, IndexOutOfBoundsException::new);
	}

	/**
	 * 获取子字符串或者抛出异常
	 * @param msg 字符串
	 * @param beginIndex 开始下标
	 * @param supplier 无法获取时抛出的异常
	 * @return 子字符串
	 */
	public static String getSubStringOrThrow(String msg, int beginIndex, Supplier<? extends RuntimeException> supplier) {
		if (beginIndex < INDEX_START || isBlank(msg)) {
			throw supplier.get();
		}
		return msg.substring(beginIndex);
	}

	/**
	 * 获取子字符串或者抛出异常
	 * @param msg 字符串
	 * @param startIndex 开始下标
	 * @param endIndex 结束下标
	 * @return 子字符串
	 */
	public static String getSubStringOrThrow(String msg, int startIndex, int endIndex) {
		return getSubStringOrThrow(msg, startIndex, endIndex, IndexOutOfBoundsException::new);
	}

	/**
	 * 获取子字符串或者抛出异常
	 * @param msg 字符串
	 * @param beginIndex 开始下标
	 * @param endIndex 结束下标
	 * @param supplier 无法获取时抛出的异常
	 * @return 子字符串
	 */
	public static String getSubStringOrThrow(String msg, int beginIndex, int endIndex, Supplier<? extends RuntimeException> supplier) {
		if (beginIndex < INDEX_START || isBlank(msg) || msg.length() <= endIndex) {
			throw supplier.get();
		}
		return msg.substring(beginIndex, endIndex);
	}

	public static String getNon0Str(String hexString, int removeCount) {
		if (hexString == null || hexString.trim().isEmpty() || removeCount <= 0) {
			return hexString == null ? "" : hexString.trim();
		}

		hexString = hexString.trim();

		// 遍历开头的字符，删除不超过removeCount个'0'
		int i = 0;
		while (i < removeCount && i < hexString.length() && hexString.charAt(i) == '0') {
			i++;
		}

		return hexString.substring(i);
	}

	/**
	 * 将字符串格式化为固定长度：
	 * 1. 如果长度 > removeCount，删除前面的字符直到长度为removeCount
	 * 2. 如果长度 < removeCount，在前面补0直到长度为removeCount
	 * 3. 如果长度 = removeCount，保持不变
	 *
	 * @param str 输入字符串
	 * @param targetLength 目标长度
	 * @return 格式化后的字符串
	 */
	public static String formatFixedLength(String str, int targetLength) {
		if (str == null) {
			str = "";
		}

		str = str.trim();

		if (str.length() > targetLength) {
			// 情况1：太长，删除前面的字符
			return str.substring(str.length() - targetLength);
		} else if (str.length() < targetLength) {
			// 情况2：太短，前面补0
			StringBuilder sb = new StringBuilder(targetLength);
			for (int i = 0; i < targetLength - str.length(); i++) {
				sb.append('0');
			}
			sb.append(str);
			return sb.toString();
		} else {
			// 情况3：正好
			return str;
		}
	}

	public static String padTo15Digits(String str) {
		int fixedLength = 15;
		str = str.trim();
		if (str.length() == fixedLength) {
			return str;
		}
		if (str.length() > fixedLength) {
			return getNon0Str(str, str.length() - fixedLength);
		}
		// 使用String.format补零
		return String.format("%015d", Integer.parseInt(str));
	}

	public static void main(String[] args) {
		System.out.println(getNon0Str("00000000",3));
	}
}
