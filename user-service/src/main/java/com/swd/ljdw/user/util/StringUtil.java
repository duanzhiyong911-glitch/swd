package com.swd.ljdw.user.util;

import cn.hutool.core.util.StrUtil;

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

	/**
	 * 分解字符串(Long)
	 */
	public static List<Long> getLongListByPoint(String param, Boolean reverse) {
		if (StringUtil.isBlank(param)) {
			return new ArrayList<>();
		}
		String[] params = param.trim().split("\\.");
		List<Long> resultList = new ArrayList<>();
		for (String parm : params) {
			if (StringUtil.isEmpty(parm)) {
				continue;
			}
			resultList.add(Long.parseLong(parm));
		}
		if (reverse) {
			Collections.reverse(resultList);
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
	 * 获取父级链路 . + userID + .
	 * @author saiuna
	 * @Date: 2021/7/2  17:58
	 */
	@Deprecated
	public static String getParentLink(Long userId) {
		return String.format(".%d.", userId);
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
				.filter(f -> StringUtil.isNotBlank(f) && com.swd.ljdw.user.util.NumberUtils.isNumericzidai(f.trim()))
				.distinct()
				.map(s -> Long.valueOf(s.trim()))
				.collect(Collectors.toList());
		return collect;
	}






	public static void main(String[] args){
//		String param = "  a,b,c,d  ";
//		String[] params=param.trim().split(",");
//		System.out.println(Arrays.toString(params));


		System.out.println(getParentLink(1681L));

	}

}
