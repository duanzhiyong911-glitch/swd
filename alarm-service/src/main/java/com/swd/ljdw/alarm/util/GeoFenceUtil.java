package com.swd.ljdw.alarm.util;


import com.swd.ljdw.alarm.entity.dto.mid.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * 电子围栏工具类
 * @author Leon
 * 2017年11月30日 上午9:11:14
 */
public class GeoFenceUtil {
	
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

}
