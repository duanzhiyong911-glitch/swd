package com.swd.ljdw.alarm.util;

import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.commons.constant.PlatformConstant;

import java.math.BigDecimal;
import java.util.List;

/**
 * 地图工具类
 * 
 * @author Leon 2017年7月14日 下午4:37:02
 */
public class MapUtils {
	private static double EARTH_RADIUS = 6371.393;

	private static double rad(double d) {
		return d * Math.PI / 180.0;
	}

	/**
	 * 判断是否在电子围栏内
	 * @param
	 * @param pts
	 * @return
	 */
	public static boolean isInPolygon(Double lon,Double lat, List<Point> pts) {
		Point point=new Point(lon,lat);
		int N = pts.size();
		boolean boundOrVertex = true;
		int intersectCount = 0;// 交叉点数量
		double precision = 2e-10; // 浮点类型计算时候与0比较时候的容差
		Point p1, p2;// 临近顶点
		Point p = point; // 当前点

		p1 = pts.get(0);
		for (int i = 1; i <= N; ++i) {
			if (p.equals(p1)) {
				return boundOrVertex;
			}

			p2 = pts.get(i % N);
			if (p.getX() < Math.min(p1.getX(), p2.getX()) || p.getX() > Math.max(p1.getX(), p2.getX())) {
				p1 = p2;
				continue;
			}

			// 射线穿过算法
			if (p.getX() > Math.min(p1.getX(), p2.getX()) && p.getX() < Math.max(p1.getX(), p2.getX())) {
				if (p.getY()<= Math.max(p1.getY(), p2.getY())) {
					if (p1.getX() == p2.getX() && p.getY() >= Math.min(p1.getY(), p2.getY())) {
						return boundOrVertex;
					}

					if (p1.getY() == p2.getY()) {
						if (p1.getY() == p.getY()) {
							return boundOrVertex;
						} else {
							++intersectCount;
						}
					} else {
						double xinters = (p.getX() - p1.getX()) * (p2.getY() - p1.getY()) / (p2.getX() - p1.getX()) + p1.getY();
						if (Math.abs(p.getY() - xinters) < precision) {
							return boundOrVertex;
						}

						if (p.getY() < xinters) {
							++intersectCount;
						}
					}
				}
			} else {
				if (p.getX() == p2.getX() && p.getY() <= p2.getY()) {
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

	/**
	 * 根据经纬度获取URL
	 * @param lang
	 * @param lonc
	 * @param latc
	 * @return
	 */
	public static String getURL(String lang, Double lonc, Double latc){
		if("zh_CN".equals(lang) || "cn".equals(lang) || "ZH_CN".equals(lang) || "CN".equals(lang) || lang == null ){
			return PlatformConstant.interiorURL + PlatformConstant.latStr + latc + "&" + PlatformConstant.lngStr + lonc;
		}
		return PlatformConstant.foreignURL + latc + ',' + lonc;
	}
	/**
	 * 计算两个经纬度之间的距离 单位：米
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
	 * 点到线段的最短距离
	 * 点(lng,lat)到线段12[(lng1,lat1),(lng2,lat2)]的最短距离
	 * @param lng 点的经度
	 * @param lat 点的纬度
	 * @param lng1 线段端点1的经度
	 * @param lat1 线段端点1的纬度
	 * @param lng2 线段端点2的经度
	 * @param lat2 线段端点2的纬度
	 * @return 点到线段的最短距离
	 */
	public static double pointToSegDist(double lng, double lat, double lng1, double lat1, double lng2, double lat2) {
		double cross = (lng2 - lng1) * (lng - lng1) + (lat2 - lat1) * (lat - lat1);
		if (cross <= 0){
			return getDistance(lng, lat, lng1, lat1);
		}
		double d2 = (lng2 - lng1) * (lng2 - lng1) + (lat2 - lat1) * (lat2 - lat1);
		if (cross >= d2){
			return getDistance(lng, lat, lng2, lat2);
		}

		BigDecimal l1 = BigDecimal.valueOf(getDistance(lng, lat, lng1, lat1));

		BigDecimal l2 = BigDecimal.valueOf(getDistance(lng, lat, lng2, lat2));

		BigDecimal l12 = BigDecimal.valueOf(getDistance(lng1, lat1, lng2, lat2));

		BigDecimal l = l1.add(l2).add(l12).divide(new BigDecimal(2), 6); // 半周长

		double s = Math.sqrt(Math.abs(l.multiply(l.subtract(l12).multiply(l.subtract(l1).multiply(l.subtract(l2)))).doubleValue()));
		return new BigDecimal(s).multiply(new BigDecimal(2)).divide(l12, 6).doubleValue();
	}
}