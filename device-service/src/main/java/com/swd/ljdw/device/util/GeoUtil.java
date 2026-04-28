package com.swd.ljdw.device.util;

import com.swd.ljdw.device.entity.pojo.Point;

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

}
