package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.service.CarFenceCacheService;
import com.swd.ljdw.alarm.service.MileageConvertService;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.util.GeoFenceUtil;
import com.swd.ljdw.alarm.util.PositionUtil;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarFenceConstant;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @description: 围栏超速报警
 * @author: yanliang
 * @create: 2025-05-06 14:02
 **/

@Slf4j
@Component
public class FenceSpeedingPlatformAlarmProducer extends AbstractPlatformAlarmProducer {

	@Resource
	private CarService carService;
	@Resource
	private CarFenceCacheService carFenceCacheService;
	@Resource
	private MileageConvertService mileageConvertService;

	@Override
	public String doProduce (PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {

		return buildFenceAlarm(prePosition, position);
	}

	private String buildFenceAlarm (PositionDto prePosition, PositionDto position) {

		List<CarFence> carFenceList = carFenceCacheService.getCarFenceByImei(position.getImei());
		if (CollectionUtils.isEmpty(carFenceList)) {
			return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
		}
		
		StringJoiner stringJoiner = new StringJoiner(":");

		for (CarFence carFence : carFenceList) {
			if (isSpeedLimitInvalidFence(carFence)) {
				continue;
			}

			if (CarFenceConstant.Polygon.equals(carFence.getType()) || CarFenceConstant.Circle.equals(carFence.getType())) {
				List<Point> points = GeoFenceUtil.getPoints(carFence.getPoints());
				String      alarm  = judgeAlarm(prePosition,position, carFence, points, carFence.getType());
				if (StringUtils.isNotBlank(alarm)) {
					stringJoiner.add(alarm);
				}
			} else if (CarFenceConstant.District.equals(carFence.getType())) {
				//行政围栏由多个多边形围栏构成，存储的数据用“_”分割
				String[] pointArray = carFence.getPoints().split("_");
				for (String point : pointArray) {
					List<Point> points = GeoFenceUtil.getPoints(point);
					String      alarm  = judgeAlarm(prePosition,position, carFence, points, carFence.getType());
					if (StringUtils.isNotBlank(alarm)) {
						stringJoiner.add(alarm);
					}
				}
			}else {
				log.warn("未知围栏类型[{}]", carFence);
			}
		}
		String alarms = stringJoiner.toString();
		return StringUtils.isBlank(alarms) ? PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE : alarms;
	}

	/**
	 * 判断是否满足围栏限速报警
	 */
	private String judgeAlarm (PositionDto prePosition,PositionDto position, CarFence carFence, List<Point> points, Integer fenceShape) {

		boolean inFenceCurrent = false;
		//判断当前是否在围栏内
		if (CarFenceConstant.Polygon.equals(fenceShape)) {
			inFenceCurrent = PositionUtil.isInPolygon(position.getLon(), position.getLat(), points);
		} else if (CarFenceConstant.Circle.equals(fenceShape)) {
			inFenceCurrent = PositionUtil.isInCircle(position.getLon(), position.getLat(), points, carFence.getRadius());
		}

		Integer speed      = Optional.ofNullable(position).map(PositionDto::getSpeed).orElse(0);
		BigDecimal speedLimit = carFence.getSpeedLimit();
		//单位默认公里每小时
		String speedUnit ="km/h";
		if (Objects.nonNull(position.getCarId())) {
			CarDto carDto = carService.getByCarId(position.getCarId());
			// 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
			speedUnit = mileageConvertService.getSpeedUnit(carDto.getUserId());
		}
		convertSpeedByUnit(new BigDecimal(speed), speedUnit);
		convertSpeedByUnit(speedLimit, speedUnit);

		if (inFenceCurrent && speed > speedLimit.intValue()) {
			return getAlarm(AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM, carFence.getCarFenceId());
		}
		return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
	}

	/**
	 * 根据单位将速度转换为对应的单位的里程
	 */
	private BigDecimal convertSpeedByUnit (BigDecimal speed, String unit) {

		//长度单位为英里时 km/h转 英里
		if (! StringUtils.equals(unit, MileageConstant.KILOMETER_PER_HOUR)) {
			SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
			speed     = speedConvertDTO.getSpeed().setScale(0, RoundingMode.FLOOR);
		}
		return speed;
	}

	/**
	 * 无效围栏：开关为null 或者关闭状态
	 * @param carFence 围栏信息
	 */
	private static boolean isSpeedLimitInvalidFence (CarFence carFence) {

		return Objects.isNull(carFence.getSpeedLimitSwitch()) || carFence.getSpeedLimitSwitch() == 0;
	}

	private boolean isSamePoint (PositionDto prePosition, PositionDto position) {

		return Objects.equals(prePosition.getLon(), position.getLon()) && Objects.equals(prePosition.getLat(), position.getLat());
	}

	@Override
	public boolean shouldProduce (PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
		return notSupportOldData(position) && notSupportStatus(position) && Objects.nonNull(prePosition) && ! isSamePoint(prePosition, position);
	}
}
