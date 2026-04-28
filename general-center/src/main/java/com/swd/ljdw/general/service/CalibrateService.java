package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.pojo.Coordinate;
import com.swd.ljdw.general.entity.pojo.Point;
import com.swd.ljdw.general.entity.pojo.Position;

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
	 * @param positions
	 * @param mapType
	 */
	void calPosition(List<Position> positions,Integer mapType);

}  