package com.swd.ljdw.alarm.util;

import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.commons.constant.CarFenceConstant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 电子围栏工具类
 * @author Leon
 * 2017年11月30日 上午9:11:14
 */
public class GeoUtil {
	
	/**
	 * 经纬度字符串转points
	 * @param pointString
	 * @return
	 */
	public static List<Point> getPoints(String pointString){
		List<Point> points=new ArrayList<Point>();
		
		String[] pointArray=pointString.split(";");
		for(int i=0;i<pointArray.length;i++){
			String[] lonlat=pointArray[i].split(",");
			if(lonlat.length==2){
				points.add(new Point(Double.parseDouble(lonlat[0]),Double.parseDouble(lonlat[1])));
			}
		}
		
		return points;
	}

	/**
	 * 行政围栏多个区域时按 下户线 "_" 作为分割
	 * @author: saiuna
	 * @Date: 2020/12/3  15:27
	 */
	public static List<Point> getPoints(CarFence carFence) {
		if (carFence == null || StringUtil.isBlank(carFence.getPoints())) {
			return Collections.emptyList();
		}
		List<Point> pointList = new ArrayList<>();
		if (carFence.getType() == 2) {
			String[] pointArray = carFence.getPoints().split("_");
			boolean isMultiple = pointArray.length > 1 ? true : false;
			int size = pointArray.length;
			for (int i = 0; i < size; i++) {
				List<Point> list = getPoints(pointArray[i]);
				pointList.addAll(list);
				//是否为多区域
				if (isMultiple && i != (size - 1)) {
					//作为分割的标识符
					pointList.add(new Point(null, null, "_"));
				}
			}
		} else {
			pointList = getPoints(carFence.getPoints());
		}
		return pointList;
	}
	
	/**
	 * Points转字符串
	 * @param points
	 * @return
	 */
	public static String getPointToString(List<Point> points){
		StringBuilder result=new StringBuilder();
		int size=points.size();
		for(int i=0;i<size;i++){
			Point point=points.get(i);
			result.append(String.valueOf(point.getX())).append(",").append(String.valueOf(point.getY()));
			
			if(i!=(size-1)){
				result.append(";");
			}
		}
		
		return result.toString();
	}

	/**
	 * Points转字符串
	 * @param type
	 * @param points
	 * @return
	 */
	public static String getPointToString(Integer type, List<Point> points) {
		if (type == CarFenceConstant.FenceEnum.ADMINISTRATIVE.getCode()) {
			StringBuilder result=new StringBuilder();
			int size=points.size();
			boolean currentTag;
			boolean previousTag = false;

			for(int i=0;i<size;i++){
				Point point=points.get(i);
				currentTag = StringUtil.isNotBlank(point.getTag());
				//前置补分号
				boolean isSplit = !currentTag && i != size && i != 0 && !previousTag;
				if(isSplit){
					result.append(";");
				}
				if (currentTag) {
					//添加围栏分隔符
					previousTag = true;
					result.append(point.getTag());
				}else {
					previousTag = false;
					result.append(point.getX()).append(",").append(point.getY());
				}
			}
			return result.toString();
		} else {
			return getPointToString(points);
		}
	}
}
