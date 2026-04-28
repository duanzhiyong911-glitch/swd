package com.swd.ljdw.location.util;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.entity.po.Position;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 地图工具类
 * 
 * @author Leon 2017年7月14日 下午4:37:02
 */
@Slf4j
public class MapUtils {
	private static double EARTH_RADIUS = 6371.393;
	private static final DecimalFormat df = new DecimalFormat("0.000000");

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
	public static double GetDistance(double lng1, double lat1, double lng2, double lat2) {
		double radLat1 = rad(lat1);
		double radLat2 = rad(lat2);
		double a = radLat1 - radLat2;
		double b = rad(lng1) - rad(lng2);
		double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
		s = s * EARTH_RADIUS;
		s = Math.round(s * 1000);
		return s;
	}

	/*
	 * 计算两点对于正北方向的朝向角度 [0,360]
	 * @param {*} start format:{'latitude': 30, 'longitude': 120 }
	 * @param {*} end
	 */
	/*
	 * 计算两点对于正北方向的朝向角度 [0,360]
	 */
	public static double bearing(double lon1, double lat1, double lon2, double lat2) {
		lat1 = rad(lat1);
		lat2 = rad(lat2);
		lon1 =rad(lon1);
		lon2 = rad(lon2);
		double a = Math.sin(lon2 - lon1) * Math.cos(lat2);
		double b = Math.cos(lat1) * Math.sin(lat2) -
				Math.sin(lat1) * Math.cos(lat2) * Math.cos(lon2 - lon1);
		double angle = radiansToDegrees(Math.atan2(a, b));
		if (angle < 0) {
			angle = 360 + angle;
		}
		return angle;
	}
	/*
	 * 弧度转换为角度
	 */
	private static double radiansToDegrees(double radians) {
		double degrees = radians % (2 * Math.PI);
		return degrees * 180 / Math.PI;
	}

	/**
	 * 根据一点的坐标与距离，以及方向，计算另外一点的位置
	 * @param dir 角度，从正北顺时针方向开始计算
	 * @param startLong 起始点经度
	 * @param startLat 起始点纬度
	 * @param distance 距离，单位m
	 * @return
	 */
	public static Point calLocationByDistanceAndLocationAndDirection(double dir, double startLong,double startLat, double distance){
		//将距离转换成经度的计算公式
		double δ = distance/1000.0/EARTH_RADIUS;
		// 转换为radian，否则结果会不正确
		dir = Math.toRadians(dir);
		startLong = Math.toRadians(startLong);
		startLat = Math.toRadians(startLat);
		double lat = Math.asin(Math.sin(startLat)*Math.cos(δ)+Math.cos(startLat)*Math.sin(δ)*Math.cos(dir));
		double lon = startLong + Math.atan2(Math.sin(dir)*Math.sin(δ)*Math.cos(startLat),Math.cos(δ)-Math.sin(startLat)*Math.sin(lat));
		// 转为正常的10进制经纬度
		lon = Math.toDegrees(lon);
		lat = Math.toDegrees(lat);
		return new Point(lat, lon);
	}

	public static Point[] calLocation(double dir, double startLong,double startLat, double distance){
		Point[] points = new Point[2];

		// 第一象限、第四象限
		double dirs[] = new double[2];
		if(dir <= 180){
			dirs[0] = calibration(270 + dir);
			dirs[1] = calibration(90 + dir);
		}else {
			dirs[1] = calibration(270 + dir);
			dirs[0] = calibration(90 + dir);
		}

		// 第一个点是行进方向左边的点
		// 第二个点是行进方向右边的点
		if(dir <= 180){
			points[0] = calLocationByDistanceAndLocationAndDirection(dirs[0], startLong, startLat, distance);
			points[1] = calLocationByDistanceAndLocationAndDirection(dirs[1], startLong, startLat, distance);
		}else {
			points[1] = calLocationByDistanceAndLocationAndDirection(dirs[0], startLong, startLat, distance);
			points[0] = calLocationByDistanceAndLocationAndDirection(dirs[1], startLong, startLat, distance);
		}

		return points;
	}

	private static double calibration(double dir){
		return dir % 360;
	}

	/**
	 * 根据点位路线生成围栏
	 * */
	public static String generateFence(List<Position> positions){
//		positions = positions.subList(0, 6);
		int len = positions.size() * 2;
		Point[] points = new Point[len];
		int i=0;
		for (Position position : positions) {
			Point[] points1 = calLocation(position.getDir(), position.getLon(), position.getLat(), 100);
			points[i] = points1[0];
			points[len - i -1] = points1[1];
			i++;
		}
		return Arrays.asList(points).stream().map(v -> v.getY()+","+v.getX()).collect(Collectors.joining(";"));
	}

	/**
	 * 点到线段的最短距离
	 * 点(lng,lat)到线段12[(lng1,lat1),(lng2,lat2)]的最短距离
	 * */
	public static double pointToSegDist(double lng, double lat, double lng1, double lat1, double lng2, double lat2) {
		double cross = (lng2 - lng1) * (lng - lng1) + (lat2 - lat1) * (lat - lat1);
		if (cross <= 0){
			return GetDistance(lng, lat, lng1, lat1);
		}
		double d2 = (lng2 - lng1) * (lng2 - lng1) + (lat2 - lat1) * (lat2 - lat1);
		if (cross >= d2){
			return GetDistance(lng, lat, lng2, lat2);
		}

		BigDecimal l1 = new BigDecimal(GetDistance(lng, lat, lng1, lat1));

		BigDecimal l2 = new BigDecimal(GetDistance(lng, lat, lng2, lat2));

		BigDecimal l12 = new BigDecimal(GetDistance(lng1, lat1, lng2, lat2));

		BigDecimal l = l1.add(l2).add(l12).divide(new BigDecimal(2), 6); // 半周长

		double s = Math.sqrt(Math.abs(l.multiply(l.subtract(l12).multiply(l.subtract(l1).multiply(l.subtract(l2)))).doubleValue()));
		return new BigDecimal(s).multiply(new BigDecimal(2)).divide(l12, 6).doubleValue();
	}


	public static double pointToStraightLine(Point p, List<Point> linePoints){
		if (linePoints == null || linePoints.size() <= 1){
			return 0;
		}
		double dis = 0;
		for (int i = 0; i < linePoints.size() - 1; i++) {
			double d = pointToStraightLine(p,linePoints.get(i),linePoints.get(i+1));
			dis = dis == 0 ? d : dis > d ? d : dis;
		};
		return dis;
	}

	/**
	 * 点到直线的最短距离
	 * 点(lng,lat)到直线12[(lng1,lat1),(lng2,lat2)]的最短距离
	 * */
	public static double pointToStraightLine(double lng, double lat, double lng1, double lat1, double lng2, double lat2){
		return pointToStraightLine(
				new Point(lng, lat),
				new Point(lng1, lat1),
				new Point(lng2, lat2)
		);
	}

	/**
	 * 点到直线的最短距离
	 * 点p到直线 p0p1 的最短距离
	 * */
	public static double pointToStraightLine(Point p, Point p0, Point p1){
		double a = GetDistance(p1.getX(),p1.getY(),p0.getX(),p0.getY());
		double b = GetDistance(p.getX(),p.getY(),p0.getX(),p0.getY());
		double c = GetDistance(p1.getX(),p1.getY(),p.getX(),p.getY());

		if (Math.acos((b*b + a* a - c*c)/ (2* b * a))*180/Math.PI >= 90) return b;
		if (Math.acos((c*c+ a* a - b*b)/ (2* c * a))*180/Math.PI >= 90) return c;

		double P = (a + b + c) / 2;
		double s = Math.pow(P * (P - a) * (P - b) * (P - c),1 / 2);
		return 2 * s / a;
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
	public static String GetURL(String lang, Double lonc,Double latc){
		if("zh_CN".equals(lang) || "cn".equals(lang) || "ZH_CN".equals(lang) || "CN".equals(lang) || lang == null ){
			return PlatformConstant.interiorURL + PlatformConstant.latStr + latc + "&" + PlatformConstant.lngStr + lonc;
		}
		return PlatformConstant.foreignURL + latc + ',' + lonc;
	}


	// 抽稀集合的最小容量
	private final static Integer RAREFY_LIST_MIN_SIZE = 10;
	// 垂距限值法的阈值
	private final static Double RAREFY_VERTICAL_THRESHOLD = 0.0001;

	/**
	 * 抽稀算法之垂距限值法
	 * */
	public static List<Position> RarefyUseVerticalLimit(List<Position> positions){
		if(positions == null || positions.size() <= RAREFY_LIST_MIN_SIZE){
			return positions;
		}

		List<Position> result = new ArrayList<>();

		// 默认添加第一个和最后一个值
		result.add(positions.get(0));
		double distance;
		Position cur;
		Position pre = positions.get(0);
		Position next;
		// 以第二个点开始，计算第二个点到前一个点和后一个点所在直线的距离d；
		for (int i = 1; i < positions.size() - 1; i++) {
			cur = positions.get(i);
			next = positions.get(i+1);
			// 获取cur到直线pre-> next 的最短距离
			distance = pointToStraightLine(cur.getLon(), cur.getLat(),
					pre.getLon(), pre.getLat(),
					next.getLon(), next.getLat());
			// 如果d大于阈值，则保留当前点并重置pre
			if(distance > RAREFY_VERTICAL_THRESHOLD){
				result.add(cur);
				pre = cur;
			}
		}
		result.add(positions.get(positions.size() - 1));
		return result;
	}

	/**
	 * 抽稀算法之DP算法
	 */
	public static List<Position> RarefyUseDouglasPeuker(List<Position> positions, double threshold){

		if(positions == null || positions.size() <= RAREFY_LIST_MIN_SIZE){
			return positions;
		}

		long s = System.currentTimeMillis();
		List<Position> result = new ArrayList<>();
		RarefyUseDouglasPeuker(result, positions, positions.size() - 1, threshold);
		log.info("[RarefyUseDouglasPeuker] before size:{}; after size:{} spend time:{}",
				positions.size(), result.size(), System.currentTimeMillis() - s);
		return result;
	}

	private static Integer RarefyUseDouglasPeuker(List<Position> result, List<Position> positions, double threshold){
		if(CollUtil.isEmpty(positions)){
			return null;
		}
		if(positions.size() <= 2){
			result.addAll(positions);
			return null;
		}

		Position first = positions.get(0);
		Position last = positions.get(positions.size() - 1);

		double maxDis = 0;
		Integer maxIndex = null;
		Position cur;
		for (int i = 1; i < positions.size() - 1; i++) {
			cur = positions.get(i);
			double d = pointToSegDist(cur.getLon(), cur.getLat(), first.getLon(), first.getLat(), last.getLon(), last.getLat());
			if(d > maxDis){
				maxDis = d;
				maxIndex = i;
			}
		}

		if(maxDis < threshold){
			result.add(first);
			result.add(last);
			maxIndex = null;
		}

		return maxIndex;
	}

	private static void RarefyUseDouglasPeuker(List<Position> result, List<Position> positions, int splitIndex, double threshold){
		List<Position> left = positions.subList(0, splitIndex+1);

		Integer leftMaxIndex = RarefyUseDouglasPeuker(result, left, threshold);
		if(leftMaxIndex != null){
			RarefyUseDouglasPeuker(result, left, leftMaxIndex, threshold);
		}

		if(splitIndex == positions.size() -1){
			return;
		}

		List<Position> right = positions.subList(splitIndex+1, positions.size());
		Integer rightMaxIndex = RarefyUseDouglasPeuker(result, right, threshold);
		if(rightMaxIndex != null){
			RarefyUseDouglasPeuker(result, right, rightMaxIndex, threshold);
		}
	}

	public static void main(String[] args) {
		double lng = 106.011683;
		double lat = 37.02465;
		double dir = 59;

		Point[] points = calLocation(dir, lng, lat, 100);
		for (Point point : points) {
			System.out.println(point);
		}

		double x1 = 1;
		double y1 = 1;
		double x2 = 3;
		double y2 = 1;

		double x = 6;
		double y = 1;
		double v = pointToSegDist(x, y, x1, y1, x2, y2);
		System.out.println(v);


	}

}