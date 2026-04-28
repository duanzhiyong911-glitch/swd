package com.swd.ljdw.location.consumer.util;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.location.entity.dto.position.Point;
import java.util.*;
import java.util.Map.Entry;

public class PositionUtil {

	private static double EARTH_RADIUS = 6371.393;

	private static double rad(double d) {
		return d * Math.PI / 180.0;
	}

	/**
	 * 计算两个经纬度之间的距离
	 * @param lat1
	 * @param lng1
	 * @param lat2
	 * @param lng2
	 * @return
	 */
	public static double getDistance(double lng1, double lat1, double lng2, double lat2) {
		double radLat1 = rad(lat1);
		double radLat2 = rad(lat2);
		double a = radLat1 - radLat2;
		double b = rad(lng1) - rad(lng2);
		double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
		s = s * EARTH_RADIUS;
		s = Math.round(s * 1000);
		return s;
	}

	/**
	 * 判断是否在电子围栏内
	 * @param pts
	 * @return
	 */
	public static boolean isInPolygon(Double lon,Double lat, List<Point> pts) {
		Point point=new Point(lon,lat);
		int N = pts.size();
		int intersectCount = 0;// 交叉点数量
		double precision = 2e-10; // 浮点类型计算时候与0比较时候的容差
		Point p1, p2;// 临近顶点
		Point p = point; // 当前点

		p1 = pts.get(0);
		for (int i = 1; i <= N; ++i) {
			if (p.equals(p1)) {
				return true;
			}

			p2 = pts.get(i % N);
			if (p.getX() < Math.min(p1.getX(), p2.getX()) || p.getX() > Math.max(p1.getX(), p2.getX())) {
				p1 = p2;
				continue;
			}

			// 射线穿过算法
			if (p.getX() > Math.min(p1.getX(), p2.getX()) && p.getX() < Math.max(p1.getX(), p2.getX())) {
				if (p.getY()<= Math.max(p1.getY(), p2.getY())) {
					if (Objects.equals(p1.getX(),p2.getX()) && p.getY() >= Math.min(p1.getY(), p2.getY())) {
						return true;
					}

					if (Objects.equals(p1.getY(), p2.getY())) {
						if (Objects.equals(p1.getY(), p.getY())) {
							return true;
						} else {
							++intersectCount;
						}
					} else {
						double xinters = (p.getX() - p1.getX()) * (p2.getY() - p1.getY()) / (p2.getX() - p1.getX()) + p1.getY();
						if (Math.abs(p.getY() - xinters) < precision) {
							return true;
						}

						if (p.getY() < xinters) {
							++intersectCount;
						}
					}
				}
			} else {
				if (Objects.equals(p.getX(), p2.getX()) && p.getY() <= p2.getY()) {
					Point p3 = pts.get((i + 1) % N);
					if (p.getX() >= Math.min(p1.getX(), p3.getX()) && p.getX() <= Math.max(p1.getX(), p3.getX())) {
						++intersectCount;
					} else {
						intersectCount += 2;
					}
				}
			}
			p1 = p2;
		}
		if (intersectCount % 2 == 0) {// 偶数在多边形外
			return false;
		} else { // 奇数在多边形内
			return true;
		}
	}

	public static boolean isInCircle(Double lon,Double lat, List<Point> pts, Integer radius) {
		Point point = pts.get(0);
		double distance = getDistance(lon, lat, point.getX(), point.getY());
		if(distance<=radius) {
			return true;
		}
		return false;
	}

	//status
    public static Set<Integer> statusString2Set(String statusStr) {
		return string2Set(statusStr, ":");
    }

    public static String statusSet2String(Set<Integer> alarmTypes) {
		return set2String(alarmTypes,":");
    }

    //alarm
    public static String alarmSet2String(Set<Integer> alarmTypes) {
		return set2String(alarmTypes,":");
    }

    public static String alarmMap2String(Map<String,String> alarmMap) {
		return map2String(alarmMap, ",", ":");
    }

    public static Map<String,String> alarmExString2Map(String alarm) {
		return string2Map(alarm, ",", ":");
    }

    //exData
    public static String exDataMap2String(Map<String,String> exDataMap) {
		return map2String(exDataMap, "=", ";");
    }

    public static Map<String,String> exDataString2Map(String exData) {
		return string2Map(exData, "=", ";");
    }

    private static Set<Integer> string2Set(String setStr, String split){
    	if(CharSequenceUtil.isBlank(setStr)) {
    		return new HashSet<>(0);
    	}
    	String[] strs = setStr.split(split);
    	Set<Integer> set = new HashSet<>();
    	for(String str:strs) {
    		//::5
        	if(CharSequenceUtil.isBlank(str)) {
        		continue;
        	}
    		set.add(Integer.parseInt(str));
    	}
    	return set;
    }

    private static String set2String(Set<Integer> statusSet, String split) {
		StringBuilder setStr = new StringBuilder("");
		if(statusSet==null||statusSet.size()==0) {
			return setStr.toString();
		}
		Set<Integer> statusTreeSet = new TreeSet<>(statusSet);
		int i=0;
		for(Integer status:statusTreeSet) {
			i++;
			if(i==statusSet.size()) {
				setStr.append(status);
				break;
			}
			setStr.append(status+split);
		}
		return setStr.toString();
    }

    private static Map<String,String> string2Map(String mapStr, String keyValueSplit, String pairSplit){
    	if(CharSequenceUtil.isBlank(mapStr)) {
    		return new HashMap<>(0);
    	}
    	String[] paires = mapStr.split(pairSplit);
    	Map<String,String> map = new TreeMap<>();
    	for(String keyValue:paires) {
    		//;v=4190;power=100;s=0;st=1562745834
        	if(CharSequenceUtil.isBlank(keyValue)) {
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

    private static String map2String(Map<String,String> map, String keyValueSplit, String pairSplit) {
    	StringBuilder mapStr = new StringBuilder("");
    	if(map==null||map.size()==0) {
    		return mapStr.toString();
    	}

    	Map<String,String> treeMap = new TreeMap<>(map);
		int i=0;
		for(Entry<String,String> entry:treeMap.entrySet()) {
			String kv = entry.getKey();
			if(CharSequenceUtil.isNotBlank(entry.getValue())) {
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

    public static Map<String,String> exDataMapCopy(Map<String,String> map) {
    	if(map==null||map.size()==0) {
    		return new TreeMap<String,String>();
    	}
    	Map<String,String> res = new TreeMap<>();
		for(Entry<String, String> entry:map.entrySet()) {
			res.put(entry.getKey(), entry.getValue());
		}
		return res;
    }



}
