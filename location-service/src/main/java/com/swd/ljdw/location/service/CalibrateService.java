package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.entity.dto.third.Coordinate;
import com.swd.ljdw.location.entity.po.Position;

import java.util.List;

/**
 * 校准service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CalibrateService {  
	/**
	 * 通用校准接口
	 * @param point
	 * @param from
	 * @param to
	 */
	Point calibrate(Point point, Integer from, Integer to);

	/**
	 * 获取校准点
	 */
	Point calibrateOffSet(double lo, double la, int mapType);

	/**
	 * 通用校准经纬度
	 * @param lat
	 * @param lon
	 * @param mapType
	 * @return
	 */
	Coordinate calCoordinate(Double lat, Double lon, Integer mapType);
	/**
	 * 校准位置
	 * @param position
	 * @param mapType
	 */
	void calPosition(Position position, Integer mapType);
	
	/**
	 * 校准轨迹
	 * @param position
	 * @param mapType
	 */
	void calPosition(List<Position> positions,Integer mapType);

	
	/**
	 * 校准电子围栏
	 * @param geo
	 * @param mapType
	 */
//	void calGeo(Geo geo,Integer oriMapType,Integer targetMapType);

}  