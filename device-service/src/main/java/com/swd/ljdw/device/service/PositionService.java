package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.device.entity.pojo.CarInfoMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.TerminalStatus;
import com.swd.ljdw.device.entity.pojo.carTask.CarTaskDto;
import com.swd.ljdw.device.entity.pojo.statussta.GroupByCarSta;

import java.util.List;
import java.util.Map;

/**
 * 位置轨迹service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface PositionService {

	/**
	 * 轨迹查询
	 * @param imei
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<Position> getByImeiAndTime(String imei,String startTime,String endTime,Integer mapType);

	/**
	 *	今日里程
	 */
	Integer getTodayMileage(Long carId, Integer timeZoneSecond);

	void deleteByImei(String imei);

	void iccidHandle(TerminalStatus terStatus);

	void carInfoHandle(CarInfoMsg carInfoMsg);

    void getArchiveOverviewData(List<Long> allCar, Map<Long, CarTaskDto> imeiMap, List<String> imeis, String startTime, String endTime);

	List<GroupByCarSta> getOverSpeedGroupByImei(List<String> imeis, String afterArchiveStart, String afterArchiveEnd);

	List<GroupByCarSta> getMileageImeiSta(List<String> imeis, String afterArchiveStart, String afterArchiveEnd);

	List<GroupByCarSta> mileageImeiSta(List<PositionDto> positionsDB);

    Integer getByImeiAndTimeCount(String imei, String startTime, String endTime, Integer mapBaidu);

	List<PositionDto> getSeqPageByImeiAndTime(String imei, String startTime, String endTime, Integer mapBaidu, Integer offset, Integer pageSize);
}