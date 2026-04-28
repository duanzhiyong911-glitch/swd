package com.swd.ljdw.alarm.util;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.alarm.entity.dto.mid.CarAlarmTypeId;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 字符串实体类
 * @author Leon
 * 2014-4-11 上午11:42:24
 */
public class StringUtil {

	/**
	 * 字符串转List，使用separator分隔
	 * */
	public static <T> List<T> getList(String params, String separator, Class<T> clazz){
		List<T> result = new LinkedList<>();
		if (params != null && params.trim().length() > 0) {
			String[] arr = params.split(separator);
			for (String s : arr) {
				if(StrUtil.isBlank(s)){
					continue;
				}
				try{
					Constructor<T> constructor = clazz.getConstructor(String.class);
					T t = constructor.newInstance(s);
					result.add(t);
				}catch (Exception e){
					throw new RuntimeException("不支持转换的类型：" + clazz.getName());
				}
			}
		}
		return result;
	}
	
	/**分解字符串(整形)*/
	public static List<Integer> getIntegerList(String param){
		if(StringUtil.isBlank(param)){
			return new ArrayList<>();
		}
		
		String[] params=param.trim().split(",");
		List<Integer> resultList= new ArrayList<>();
		for(String par:params){
			resultList.add(Integer.parseInt(par));
		}
		
		return resultList;
	}

	/**分解字符串(Long)*/
	public static List<Long> getLongListByPoint(String param){
		if(StringUtil.isBlank(param)){
			return new ArrayList<>();
		}
		String[] params=param.trim().split("\\.");
		List<Long> resultList= new ArrayList<>();
		for(String parm:params){
			if(StringUtil.isEmpty(parm)){
				continue;
			}
			resultList.add(Long.parseLong(parm));
		}

		return resultList;
	}

	/**分解字符串(Long)*/
	public static List<Long> getLongList(String param){
		if(StringUtil.isBlank(param)){
			return new ArrayList<>();
		}
		
		String[] params=param.trim().split(",");
		List<Long> resultList= new ArrayList<>();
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

	/**
	 * 通用集合构造字符串-- 仅限基础类型(字符串需要额外补充 单引号， 改用其他)
	 * @author saiuna
	 * @Date: 2021/3/24  15:17
	 */
	public static String getCollectToString(Collection collect) {
		StringJoiner result = new StringJoiner(",");
		collect.forEach(e -> result.add(e.toString()));
		return result.toString();
	}

	/**
	 * 通用集合构造字符串-- 带单引号
	 * @author saiuna
	 * @Date: 2021/3/24  15:17
	 */
	public static String getCollecToStringWithApostrophe(Collection collect) {
		StringJoiner result = new StringJoiner(",");
		collect.forEach(e -> result.add("'" + e + "'"));
		return result.toString();
	}

	/**
	 * 构造字符串
	 */
	public static String getListStringLong(List<Long> ids) {
		StringBuffer result = new StringBuffer();
		for (int i = 0, length = ids.size(); i < length; i++) {
			result.append(ids.get(i));
			if (i != (length - 1)) {
				result.append(",");
			}
		}
		return result.toString();
	}

	/**
	 * 构造字符串
	 */
	public static String getArrayListString(List<String> paramList) {
		StringBuffer result = new StringBuffer();

		for (int i = 0, length = paramList.size(); i < length; i++) {
			result.append("'" + paramList.get(i) + "'");

			if (i != (length - 1)) {
				result.append(",");
			}
		}

		return result.toString();
	}

	/**
	 * 构造字符串
	 */
	public static String getArrayList(List<String> paramList) {
		StringBuffer result = new StringBuffer();

		for (int i = 0, length = paramList.size(); i < length; i++) {
			result.append(paramList.get(i));
			if (i != (length - 1)) {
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

	public static String getSimpleUUID(){
		return UUID.randomUUID().toString().replace("-", "").toUpperCase();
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

	/**
	 * 检查字符串是否为空
	 *
	 * @param str
	 * @return
	 */
	public static boolean isBlank(String... str) {
		boolean flag = false;
		for (String s : str) {
			flag = isBlank(s);
		}
		return flag;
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
    
    
    public static String map2String(Map<Object,Object> map) {
		return map2String(map, "=", ";");
    }
    
    public static Map<String,String> string2Map(String kvStr) {
		return string2Map(kvStr, "=", ";");
    }
    
    private static String map2String(Map<Object,Object> map, String keyValueSplit, String pairSplit) {
    	StringBuilder mapStr = new StringBuilder("");
    	if(map==null||map.size()==0) {
    		return mapStr.toString();
    	}
    	
    	Map<Object,Object> treeMap = new TreeMap<>(map);
		int i=0;
		for(Entry<Object,Object> entry:treeMap.entrySet()) {
			Object kv = entry.getKey();
			if(StringUtil.isNotBlank(entry.getValue().toString())) {
				kv = kv+ keyValueSplit+ entry.getValue();
			}
			if(i== map.size()-1) {
				mapStr.append(kv);
				break;
			}
			mapStr.append(kv+pairSplit);
			i++;
		}
		return mapStr.toString();
    }
    
    private static Map<String,String> string2Map(String mapStr, String keyValueSplit, String pairSplit){
    	if(StringUtil.isBlank(mapStr)) {
    		return new HashMap<>(0);
    	}
    	String[] paires = mapStr.split(pairSplit);
    	Map<String,String> map = new TreeMap<>();
    	for(String keyValue:paires) {
    		//;v=4190;power=100;s=0;st=1562745834
        	if(StringUtil.isBlank(keyValue)) {
        		continue;
        	}
    		String[] kv = keyValue.split(keyValueSplit);
    		if(kv.length>=2) {
    			map.put(kv[0], kv[1]);
    		}else {
    			map.put(kv[0], "");
    		}
    	}
    	return map;
    }

	/**
	 * 根据给定的正则表达式返回匹配到的字符串
	 *
	 * @param regex
	 * @param content
	 * @return
	 */
	public static String getMatchStr(String regex, String content) {
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(content);
		if (matcher.find()) {
			for (int i = 0; i <= matcher.groupCount(); i++) {
				return matcher.group(i).replace("'", "");
			}
		}
		return null;
	}

	/**
	 * 获取指定长度的数字与大小写
	 * @author saiuna
	 * @Date: 2021/5/14  15:13
	 */
	public static String getStringRandom(int len) {
		len = len > 0 ? len : 16;
		int f =0;
		char[] pwd = new char[len];
		for(int i = 0 ; i<len;i++){
			//随机生成0，1，2三个数中的一个f，作为判断条件
			f = (int)(Math.random()*3);
			//System.out.println(f);
			if(f==0){
				//生成0-9之间的随机数字
				pwd[i] = (char)('0'+Math.random()*10);
				continue;
			}
			if(f==1){
				//随机生成一个小写字母
				pwd[i] = (char)('a'+ Math.random()*26);
				continue;
			}
			//随机生成一个大写字母
			pwd[i] =(char)('A'+Math.random()*26);
		}
		return new String(pwd);
	}

	/**
	 * 获取正确且不重复的Long List
	 * @param params
	 * @return split with ","
	 */
	public static List<Long> getNonRepeatLongList(String params) {
		return getNonRepeatLongList(params, ",");
	}
	/**
	 * 获取正确且不重复的Long List
	 * @param params
	 * @param regex the delimiting regular expression
	 * @return
	 */
	public static List<Long> getNonRepeatLongList(String params, String regex) {
		if (isBlank(params)) {
			return Collections.emptyList();
		}
		String[] split = params.trim().split(regex);
		List<Long> collect = Arrays.stream(split)
				.filter(f -> StringUtil.isNotBlank(f) && NumberUtils.isNumericzidai(f.trim()))
				.distinct()
				.map(s -> Long.valueOf(s.trim()))
				.collect(Collectors.toList());
		return collect;
	}

	/**分解告警字符串*/
	public static List<CarAlarmTypeId> parseAlarmString(String alarmString) {
		List<CarAlarmTypeId> carAlarmTypeIds = new ArrayList<>();

		String[] alarmTypeArray = alarmString.split(":");
		for (String alarmType : alarmTypeArray) {
			if (alarmType.length() > 0) {
				String[] attrArray = alarmType.split(",");
				if (attrArray.length > 1) {
					CarAlarmTypeId carAlarmTypeId=new CarAlarmTypeId();
					carAlarmTypeId.setAlarmType(Integer.parseInt(attrArray[0]));
					carAlarmTypeId.setId(attrArray[1]);
					carAlarmTypeIds.add(carAlarmTypeId);
				} else {
					CarAlarmTypeId carAlarmTypeId=new CarAlarmTypeId();
					carAlarmTypeId.setAlarmType(Integer.parseInt(attrArray[0]));
					carAlarmTypeIds.add(carAlarmTypeId);
				}
			}
		}

		return carAlarmTypeIds;
	}


	public static Map<String,String> string2ExDataMap(String kvStr) {
		return string2Map(kvStr, "=", ";");
	}

	/**
	 * 版本号比较（支持格式：x.y.z / x.y / x，如5.8.0、5.8、5）
	 * @param version1 待比较版本号1
	 * @param version2 待比较版本号2
	 * @return
	 * 1: version1 > version2；
	 * 0: 相等；
	 * -1: version1 < version2
	 */
	public static int compareVersion(String version1, String version2) {
		// 1. 空值处理：null视为比任何非null版本小，两个null相等
		if (version1 == null && version2 == null) {
			return 0;
		}
		if (version1 == null) {
			return -1;
		}
		if (version2 == null) {
			return 1;
		}

		// 2. 分割版本号为数字段（按.分割）
		String[] v1Segments = version1.split("\\.");
		String[] v2Segments = version2.split("\\.");

		// 3. 取最长长度，逐段比较（短版本号补0）
		int maxLength = Math.max(v1Segments.length, v2Segments.length);
		for (int i = 0; i < maxLength; i++) {
			// 转换当前段为数字（非数字/空段视为0）
			int v1Num = i < v1Segments.length ? parseVersionSegment(v1Segments[i]) : 0;
			int v2Num = i < v2Segments.length ? parseVersionSegment(v2Segments[i]) : 0;

			// 逐段比较，发现差异立即返回
			if (v1Num > v2Num) {
				return 1;
			} else if (v1Num < v2Num) {
				return -1;
			}
		}

		// 4. 所有段都相等
		return 0;
	}

	/**
	 * 版本号单段解析（处理非数字场景，转为0）
	 */
	private static int parseVersionSegment(String segment) {
		if (StringUtils.isBlank(segment)) {
			return 0;
		}
		try {
			return Integer.parseInt(segment.trim());
		} catch (NumberFormatException e) {
			// 非数字段（如5.8.x）视为0
			return 0;
		}
	}
}
