package com.swd.ljdw.alarm.util;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.commons.constant.PlatformConstant;

import java.util.*;

/**
 * 地理位置类
 * @author: saiuna
 * @Date: 2020/9/22  10:36
 */
public class PositionUtil {
    private static double EARTH_RADIUS = 6371.393;

    private static double rad(double d) {
        return d * Math.PI / 180.0;
    }
    /**
     * 生成 国内 地址url
     * @author: saiuna
     * @Date: 2020/9/22  10:44
     */
    public static String getLocalPositionUrl(Double lat, Double lon) {
        if (lat == null || lon == null) {
            return "";
        }
        return PlatformConstant.interiorURL + PlatformConstant.latStr+lat + "&" + PlatformConstant.lngStr + lon;
    }

    /**
     * 生成 国外 地址url
     * @author: saiuna
     * @Date: 2020/9/22  10:44
     */
    public static String getForeignPositionUrl(Double lat, Double lon) {
        if (lat == null || lon == null) {
            return "";
        }
        return PlatformConstant.foreignURL + lat + "," + lon;
    }

    /***
     * 自动生成国内/外 地址
     * @param lat
     * @param lon
     * @param isLocal return china url if true
     * @return
     */
    public static String getPositionUrl(Double lat, Double lon, boolean isLocal) {
        if (isLocal) {
            return getLocalPositionUrl(lat, lon);
        }
        return getForeignPositionUrl(lat, lon);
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
     * 判断是否在围栏内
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

    public static Map<String,String> alarmExString2Map(String alarm) {
        return string2Map(alarm, ",", ":");
    }

    //exData
    public static String exDataMap2String(Map<String,String> exDataMap) {
        return map2String(exDataMap, "=", ";");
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
            if(kv.length>=2) {
                map.put(kv[0], kv[1]);
            }else {
                map.put(kv[0], "");
            }
        }
        return map;
    }

    public static Map<String,String> exDataString2Map(String exData) {
        return string2Map(exData, "=", ";");
    }

    private static String map2String(Map<String,String> map, String keyValueSplit, String pairSplit) {
        StringBuilder mapStr = new StringBuilder("");
        if(map==null||map.size()==0) {
            return mapStr.toString();
        }

        Map<String,String> treeMap = new TreeMap<>(map);
        int i=0;
        for(Map.Entry<String,String> entry:treeMap.entrySet()) {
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

    public static boolean isInCircle(Double lon,Double lat, List<Point> pts, Integer radius) {
        Point point = pts.get(0);
        double distance = getDistance(lon, lat, point.getX(), point.getY());
        if(distance<=radius) {
            return true;
        }
        return false;
    }
}
