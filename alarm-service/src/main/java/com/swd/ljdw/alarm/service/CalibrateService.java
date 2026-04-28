package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanAddDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanUpdateDto;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.UserFence;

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
	Coordinate calCoordinate(Double lat, Double lon, Integer mapType);

	void calCarFence(CarFence carFence, Integer oriMapType, Integer targetMapType);

	void calPathPlanAdd(PathPlanAddDto pathPlanAddDto);

	void calPathPlanUpdate(PathPlanUpdateDto pathPlanUpdateDto, Integer oriMapType, Integer targetMapType);

    Point calibrate(Point point, Integer original, Integer mapType);

	void calCarAlarm(List<CarAlarm> carAlarms, Integer mapType);

	void calUserFence(UserFence userFence, Integer oriMapType, Integer targetMapType);
}