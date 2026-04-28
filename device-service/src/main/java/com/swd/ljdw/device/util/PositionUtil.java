package com.swd.ljdw.device.util;


import cn.hutool.core.math.MathUtil;
import com.swd.ljdw.api.pojo.device.CarStatusLocationInfo;
import com.swd.ljdw.device.entity.pojo.Point;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 地理位置类
 * @author: saiuna
 * @Date: 2020/9/22  10:36
 */
public class PositionUtil {

    /**
     * 处理车辆监控状态
     *
     * @param T extends CarStatusLocationInfo
     * @return
     */
    /**
     * 处理车辆监控状态
     *
     * @param T extends CarStatusLocationInfo
     * @return
     */
    public static<T extends CarStatusLocationInfo> void dealWithCarStatus(List<T> treeCars) {
        LogUtil.info("start dealWithCarStatus");
        treeCars = treeCars.stream().filter(f -> f.getLat() != 0 || f.getLat() != 0)
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(treeCars)){
            return;
        }
        // 筛选出离中心点最近的80%点
        double centerX = 0.0;
        double centerY = 0.0;

        // 计算中心坐标
        for (CarStatusLocationInfo treeCar : treeCars) {
            if(treeCar.getLat() == 0|| treeCar.getLon() == 0){
                continue;
            }
            centerX += treeCar.getLon();
            centerY +=  treeCar.getLat();
        }
        int n = treeCars.size();
        centerX /= n;
        centerY /= n;

        // 计算每个位置到中心点的距离
        for (CarStatusLocationInfo treeCar : treeCars) {
            double distance = MapUtils.GetDistance(treeCar.getLon(), treeCar.getLat(), centerX, centerY);
            treeCar.setDistance(distance);
        }

        // 根据距离排序
        Collections.sort(treeCars, (o1, o2) -> o2.getDistance() - o1.getDistance() > 0 ? -1 : 1);
        // 找到距离最近的80%位置
        double v = treeCars.size() * 0.8;
        int closest80PercentIndex = (int) Math.round(v);
        // 检查最近的80%位置的状态
        for (int i = 0; i < closest80PercentIndex; i++) {
            CarStatusLocationInfo carStatusLocationInfo = treeCars.get(i);
            carStatusLocationInfo.setShow("1");
        }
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
    
    public static Map<String,String> exDataString2Map(String exData) {
        return string2Map(exData, "=", ";");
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
}
