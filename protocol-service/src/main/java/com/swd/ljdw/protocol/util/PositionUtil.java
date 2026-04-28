package com.swd.ljdw.protocol.util;

import com.swd.ljdw.protocol.constant.PacketShare;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import java.util.Set;

public class PositionUtil {

    public static String statusSet2String(Set<Integer> statusTypes) {
		return list2String(new ArrayList<Integer>(statusTypes),":");
    }
	public static String statusStringSet2String(Set<String> statusTypes) {
		return stringList2String(new ArrayList<String>(statusTypes),":");
	}
    public static String alarmSet2String(Set<Integer> alarmTypes) {
		return list2String(new ArrayList<Integer>(alarmTypes),":");
    }
    
    public static String exDataMap2String(Map<String,String> exDataMap) {
		return map2String(exDataMap, "=", ";");
    }
    
    public static Set<Integer> alarmString2Set(String alarm) {
    	List<Integer> list = string2List(alarm, ":");
		return new HashSet<>(list);
    }
    
    public static Map<String,String> exDataString2Map(String exData) {
		return string2Map(exData, "=", ";");
    }
    
    private static List<Integer> string2List(String listStr, String split){
    	if(StringUtil.isBlank(listStr)) {
    		return new ArrayList<>(0);
    	}
    	String[] strs = listStr.split(split);
    	List<Integer> list = new ArrayList<>(strs.length);
    	for(String str:strs) {
    		//::5
        	if(StringUtil.isBlank(str)) {
        		continue;
        	}
    		list.add(Integer.parseInt(str));
    	}
    	return list;
    }
    
    private static Map<String,String> string2Map(String mapStr, String keyValueSplit, String pairSplit){
    	if(StringUtil.isBlank(mapStr)) {
    		return new HashMap<>(0);
    	}
    	String[] paires = mapStr.split(pairSplit);
    	Map<String,String> map = new HashMap<>();
    	for(String keyValue:paires) {
    		//;v=4190;power=100;s=0;st=1562745834
        	if(StringUtil.isBlank(keyValue)) {
        		continue;
        	}
    		String[] kv = keyValue.split(keyValueSplit);
    		map.put(kv[0], kv[1]);
    	}
    	return map;
    }
    
    private static String list2String(List<Integer> list, String split) {
		StringBuilder listStr = new StringBuilder("");
		if(list==null||list.size()==0) {
			return listStr.toString();
		}
		
		for(int i=0; i<list.size();i++) {
			if(i==list.size()-1) {
				listStr.append(list.get(i));
				break;
			}
			listStr.append(list.get(i)+split);
		}
		return listStr.toString();
    }
	private static String stringList2String(List<String> list, String split) {
		StringBuilder listStr = new StringBuilder("");
		if(list==null||list.size()==0) {
			return listStr.toString();
		}

		for(int i=0; i<list.size();i++) {
			if(i==list.size()-1) {
				listStr.append(list.get(i));
				break;
			}
			listStr.append(list.get(i)+split);
		}
		return listStr.toString();
	}
    private static String map2String(Map<String,String> map, String keyValueSplit, String pairSplit) {
    	StringBuilder mapStr = new StringBuilder("");
    	if(map==null||map.size()==0) {
    		return mapStr.toString();
    	}
		int i=0;
		for(Entry<String,String> entry:map.entrySet()) {
			if(i== map.size()-1) {
				mapStr.append(entry.getKey()+keyValueSplit+entry.getValue());
				break;
			}
			mapStr.append(entry.getKey()+keyValueSplit+entry.getValue()+pairSplit);
			i++;
		}
		return mapStr.toString();
    }

	/**
	 * 经纬度转换
	 * 度数格式转十进制格式
	 * @param degree 度
	 * @param point 点
	 * @return 十进制
	 */
	public static double degreeAndPointToDec(String degree, String point) {
		return BigDecimal.valueOf(Double.parseDouble(degree) + Double.parseDouble(point) / 60)
				.setScale(PacketShare.LON_LAT_SCALE, RoundingMode.HALF_UP)
				.doubleValue();
	}
}
