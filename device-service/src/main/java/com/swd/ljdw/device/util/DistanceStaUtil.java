package com.swd.ljdw.device.util;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.business.MileageDto;
import com.swd.ljdw.device.entity.pojo.business.OilDTO;
import com.swd.ljdw.device.entity.pojo.statussta.GroupByCarSta;
import com.swd.ljdw.device.entity.pojo.statussta.MileageDaySta;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 行程统计
 * @author Leon
 * 2018年8月29日 下午9:12:02
 */
public class DistanceStaUtil {

	/**默认加油量*/
	private static final  Double OILING = -20D;

	/**消耗量*/
	private static final  Double CONSUME = 10D;
	/**行程间隔 60 分钟*/
	private static final  long DRIVE_SPAN_MILLIS_SECOND = 61 * 60 * 1000;
	/** 运动-静止 判定为停留 */
	private static final long RUN_TO_STOP_MILLIS_SECOND = 3 * 60 * 1000;

	/**获取*行程间隔 20 分钟*/
	public static long getDriveSpanTime() {
		return DRIVE_SPAN_MILLIS_SECOND;
	}
	
	public static GroupByCarSta mileageSumForSingalImei(List<Position> filterPositions){
			if(filterPositions==null||filterPositions.size()==0) {
				return null;
			}
			
			GroupByCarSta mileageImeiSta =  new GroupByCarSta();
			mileageImeiSta.setImei(filterPositions.get(0).getImei());
			mileageImeiSta.setMileage(0);
			for(Position filterPosition:filterPositions) {
				//-1是补传的数据
				if(filterPosition.getSignalMile()<=0) {
					continue;
				}
				mileageImeiSta.setMileage(mileageImeiSta.getMileage()+filterPosition.getSignalMile());
			}
		
		return mileageImeiSta;
	}


	/**
	 * 1. 使用当地时间按天进行统计,定位数据按照时间升序排列
	 * 2. 统计油耗
	 * @param positions
	 * @return
	 */
	public static List<MileageDaySta> getMileageDaySta(List<Position> positions, MileageDto mileageDto) {
		if (positions == null || positions.size() == 0) {
			return new ArrayList<>(0);
		}
		//时区
		Integer timeZoneSecond = mileageDto.getTimeZoneSecond();
		//1. 若设置了百公里油耗则不在计算油量
		List<MileageDaySta> mileageAndStopCountList = mileageAndStopCountDaySta(positions, timeZoneSecond);
		if (mileageDto.getFuelConsumption() != null && mileageDto.getFuelConsumption() > 0) {
			return mileageAndStopCountList;
		}

		//2. 根据油感统计油耗
		Map<String, MileageDaySta> mileageDayMap = new LinkedHashMap<>((int)(positions.size()/0.75) + 1);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Position initPosition = positions.get(0);
		String firstDay = DateTimeUtil.converUtC0ToLoaclTime(format, initPosition.getPointDt(), timeZoneSecond).substring(0, 10);
		String nextDay = "";

		/*
		 * 油耗计算： 两两取差值 例如： 1 和 2 取差值， 2 和 3 取差值 .....
		 * 存在因素： 期间加油了，则不能用加油后的油量与前一个之做差值运算。
		 * */
		OilDTO firstOilDTO = ExDataUtil.autoParseToBean(initPosition, OilDTO.class, false);
		OilDTO nextOilDTO;

		// 日油耗
		Map<String, Map<String, Double>> consume = new HashMap<>();
		boolean isSignalMileZero = false;

		for (int i = 0; i < positions.size(); i++) {
			Position position = positions.get(i);
			if (position.getSignalMile() <= 0) {
				isSignalMileZero = true;
				continue;
			}
			// 跳过里程为 0 直到 不为0时，需重新计算第一天的值
			if (isSignalMileZero) {
				firstDay = DateTimeUtil.converUtC0ToLoaclTime(format, position.getPointDt(), timeZoneSecond).substring(0, 10);
				firstOilDTO = ExDataUtil.autoParseToBean(position, OilDTO.class, false);
				isSignalMileZero = false;
			}

			Double firstTempOil = firstOilDTO.getOil() + firstOilDTO.getOil1();

			MileageDaySta mileageDaySta = mileageDayMap.get(firstDay);
			//添加第一个值 初始里程归0
			if (mileageDaySta == null) {
				mileageDaySta = new MileageDaySta();
				mileageDaySta.setDay(firstDay);
				//初始油耗
				mileageDaySta.setFuelConsumptionSum(0D);
				//存放当天的第一个油量值
				Map<String, Double> initOilMap = new HashMap<>();
				initOilMap.put("first", firstTempOil);
				consume.put(firstDay, initOilMap);
				mileageDayMap.put(firstDay, mileageDaySta);
			}

			if (i + 1 < positions.size()) {
				Position tempPosition = positions.get(i + 1);
				nextDay = DateTimeUtil.converUtC0ToLoaclTime(format, tempPosition.getPointDt(), timeZoneSecond).substring(0, 10);
				nextOilDTO = ExDataUtil.autoParseToBean(tempPosition, OilDTO.class, false);

				if (firstDay.equals(nextDay)) {
					//					Double firstTempOil = firstOilDTO.getOil() + firstOilDTO.getOil1();
					Double nextTempOil = nextOilDTO.getOil() + nextOilDTO.getOil1();

					// 大于0 则未加油， 也可能硬件统计有误差...
					Double diff = firstTempOil - nextTempOil;

					// 波动大于10为默认加油 且速度为0 时，视为加油 (没有空中加油的情况) ---
					Map<String, Double> t = consume.get(firstDay);
					if (diff <= OILING && tempPosition.getSpeed() == 0) {
						//加油
						t.put("first", t.get("first") + diff);
					} else if (diff < CONSUME) {
						//60s 内油耗过高 判定异常  有可能在叹空调~RV~~ god know  备注： 5%的误差
						//记录车子 最后一次油量值
						t.put("last", nextTempOil);
					}
				}
				firstOilDTO = nextOilDTO;
				firstDay = nextDay;
			}
		}

		// 里程统计、停留点统计
		Map<String, MileageDaySta> map = mileageAndStopCountList.stream().collect(Collectors.toMap(MileageDaySta::getDay, v->v));

		for (String day : map.keySet()) {
			// 补充里程为0的数据
			if (mileageDayMap.get(day) == null) {
				mileageDayMap.put(day, map.get(day));
			} else {
				mileageDayMap.get(day).setMileage(map.get(day).getMileage());
				mileageDayMap.get(day).setStopCount(map.get(day).getStopCount());
			}
		}

		List<MileageDaySta> mileageDayStaList = new ArrayList<>(mileageDayMap.size());
		for (Map.Entry<String, MileageDaySta> entry : mileageDayMap.entrySet()) {
			MileageDaySta mileageDaySta = entry.getValue();
			if (consume.containsKey(mileageDaySta.getDay())) {
				Map<String, Double> vo = consume.get(mileageDaySta.getDay());
				if (vo != null) {
					Double first = vo.get("first") == null ? 0D : vo.get("first");
					Double last = vo.get("last") == null ? 0D : vo.get("last");
					Double sum = (first - last) > 0 ? (first - last) : -1;
					mileageDaySta.setFuelConsumptionSum(sum);
				}
			}
			mileageDayStaList.add(mileageDaySta);
		}
		return mileageDayStaList;
	}



	/**
	 * 按天统计里程数和停留次数
	 * 可按时区转换
	 * 定位数据按时间升序排列
	 */
	public static List<MileageDaySta> mileageAndStopCountDaySta(List<Position> positions, Integer timeZoneSecond) {
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		Map<String,MileageDaySta> mileageDayMap = new LinkedHashMap<>();
		List<MileageDaySta> mileageDayStaList = new ArrayList<>();
		Map<String, Integer> stopCountMap = new HashMap<>();
		String curDay;
		MileageDaySta mileageDaySta;
		Position curPos;
		for(int i=0; i<positions.size(); i++) {
			curPos = positions.get(i);
			curDay = DateTimeUtil.converUtC0ToLoaclTime(curPos.getPointDt(), timeZoneSecond).substring(0, 10);
			mileageDaySta = mileageDayMap.get(curDay);
			if (mileageDaySta == null) {
				mileageDaySta = new MileageDaySta();
				mileageDaySta.setDay(curDay);
				mileageDaySta.setMileage(curPos.getSignalMile());
				mileageDayMap.put(curDay, mileageDaySta);
				mileageDayStaList.add(mileageDaySta);
			}else {
				mileageDaySta.setMileage(mileageDaySta.getMileage() + curPos.getSignalMile());
			}

			Integer stopCount = stopCountMap.get(curDay);
			if(stopCount == null){
				stopCount = 0;
				stopCountMap.put(curDay, stopCount);
			}else if(curPos.getIsStop()){
				stopCountMap.put(curDay, ++stopCount);
			}
		}

		//设置停留次数
		int stopCount;
		for(Map.Entry<String,MileageDaySta> entry:mileageDayMap.entrySet()) {
			stopCount = stopCountMap.get(entry.getKey());
			entry.getValue().setStopCount(stopCount);
		}
		return mileageDayStaList;
	}


}
