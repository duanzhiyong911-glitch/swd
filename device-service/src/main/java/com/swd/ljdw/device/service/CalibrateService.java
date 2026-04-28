package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.pojo.*;

import java.util.List;

/**
 * 校准service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CalibrateService {  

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
	CoordinateDto calCoordinate(Double lat, Double lon, Integer mapType);

	/**
	 * 校准位置
	 * @param position
	 * @param mapType
	 */
	void calPosition(Position position,Integer mapType);
	
	void calPosition(List<Position> positions, Integer mapType);
	
}