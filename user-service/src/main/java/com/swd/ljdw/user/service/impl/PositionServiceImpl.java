package com.swd.ljdw.user.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmSwitchService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.api.pojo.location.mileage.MileageData;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.constant.CarAlarmConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.EhcacheConstant;
import com.swd.ljdw.user.constant.PlatformConstant;
import com.swd.ljdw.user.constant.PoisitionConstant;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.business.MileageDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.PositionService;
import com.swd.ljdw.user.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("positionService")
public class PositionServiceImpl implements PositionService {

//	@Value("${spring.profiles.active}")
//	private String proFilesActive;
//
//	@Value("${findPos.count}")
//	private Integer findPosCount;
//
//	@Value("${findPos.timeRange}")
//	private Integer findPosTimeRange;
	@Autowired
	private CarService carService;
	@Autowired
	private RemoteCarAlarmSwitchService carAlarmSwitchService;
	@Autowired
	private RemotePositionService positionDaoService;
//	@Autowired
//	private HistoryFilterWebUtil historyFilterWebUtil;

	/**
	 * 根据OSM接口获取详细地址
	 */
	@Override
	public String getAddressByOSM(Double lat, Double lon){
		String url = String.format("%s?format=geocodejson&lat=%s&lon=%s", PlatformConstant.osmTakeAddressURL, lat, lon);
		String result = HttpClientUtil.sendGet(url);
		try{
			JSONObject jsonObject = JSON.parseObject(result);
			String label = jsonObject.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getJSONObject("geocoding").getString("label");
			List<String> addr = Arrays.asList(label.split(","));
			Collections.reverse(addr);
			return addr.stream().map(v -> v.trim()).collect(Collectors.joining());
		}catch (Exception e){
			e.printStackTrace();
			System.out.println("请求osm接口失败！");
		}
		return "";
	}


	@Override
	public MileageData mileageStaData(Long carId, String startTime, String endTime, TokenUser user) {
		MileageData data = new MileageData();
		Double totalMileage = 0.0;
		Double totalMileageMeter=0.0;
		Double fuelConsumptionSum = 0.0;
		Integer overSpeeds = 0;
		Integer stops = 0;
		List<MileageDaySta> mileageDayStas = mileageStaByDay(carId, startTime, endTime, user.getTimeZone());
		for (MileageDaySta mileageDaySta : mileageDayStas) {
			totalMileage += (mileageDaySta.getMileage()/1000D);
			totalMileageMeter += (mileageDaySta.getMileage());
			//can't be null
			fuelConsumptionSum +=  mileageDaySta.getFuelConsumptionSum()  > 0 ? mileageDaySta.getFuelConsumptionSum() : 0;
			overSpeeds += mileageDaySta.getOverSpeedCount();
			stops += mileageDaySta.getStopCount();
		}
		BigDecimal bd = new BigDecimal(totalMileage);
		BigDecimal bdt = new BigDecimal(fuelConsumptionSum);
		BigDecimal bdmeter = new BigDecimal(totalMileageMeter);
		data.setFuelConsumptionSum(bdt.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
		data.setOverSpeeds(overSpeeds);
		data.setStops(stops);
		data.setTotalMileage(bd.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
		data.setTotalMileageMeter(bdmeter.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
		return data;
	}


	@CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, key = "'mileageStaByDay_'+#carId+'_'+#startTime+'_'+#endTime+'_'+#timeZoneSecond", cacheManager = "ehCacheCacheManager")
	public List<MileageDaySta> mileageStaByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
		List<MileageDaySta> mileageDayStas=new ArrayList<>();
		CarDto car = carService.getByCarId(carId);
		if (null == car){
			log.info("设备carId:{},车辆不存在！",carId);
			return mileageDayStas;
		}
		String machineName = car.getMachineName();
		String imei = car.getImei();
		Double fuel = car.getFuelConsumption();
		/** 加载超速告警开关和值 */
		CarAlarmSwitchVo carAlarmSwitch = carAlarmSwitchService.getByCarIdAndType(car.getCarId(), CarAlarmConstant.CAR_ALARM_PUSH_OVERSPEED).getData();
		if (carAlarmSwitch == null) {
			car.setOverSpeedSwitch(false);
			car.setOverSpeedValue(120.0);
		} else {
			car.setOverSpeedSwitch(carAlarmSwitch.getIsOpen());
			/** 判断是否是数字 */
			if (NumberUtils.isNumericzidai(carAlarmSwitch.getValue())) {
				car.setOverSpeedValue(Double.parseDouble(carAlarmSwitch.getValue()));
			} else {
				car.setOverSpeedValue(120.0);
			}
		}
		Double overSpeedValue = car.getOverSpeedValue() == null ? 0 : car.getOverSpeedValue();
//		List<MileageDaySta> mileageDayStaDBs= mileageStaByDay(imei,startTime,endTime,timeZoneSecond);
		MileageDto mileageDto = new MileageDto(imei, fuel, startTime, endTime, timeZoneSecond);
		List<MileageDaySta> mileageDayStaDBs = getMileageDaySta(mileageDto, car);
		List<MileageDaySta> overSpeedDayStaDBs = overSpeedCountStaByDay(imei, startTime, endTime, timeZoneSecond);
		/**初始化数据*/
		/**时间转换为客户本地时间*/
		startTime= DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond);
		endTime=DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond);
		List<String> dates= DateTimeUtil.getBetweenDates(startTime,endTime);
		Map<String,Integer> dateMap=new HashMap<>();
		for(int i=0;i<dates.size();i++){
			dateMap.put(dates.get(i), i);
		}
		//Y R U S D, which set the  FuelConsumptionSum  a negative ！！
		for(String date:dates){
			mileageDayStas.add(new MileageDaySta(date, machineName, imei, 0, 0, 0, -1D, overSpeedValue));
		}
		/**覆盖有数据的记录*/
		if (mileageDayStaDBs.size() > 0) {
			for (MileageDaySta mileageDaySta : mileageDayStaDBs) {
				Integer index = dateMap.get(mileageDaySta.getDay());
				if (index == null) {
					continue;
				}
				mileageDayStas.get(index).setMileage(mileageDaySta.getMileage());
				mileageDayStas.get(index).setStopCount(mileageDaySta.getStopCount());
				// 默认优先 按用户设置的百公里油耗计算
				if (fuel != null && fuel > 0) {
					mileageDayStas.get(index).setFuelConsumptionSum((mileageDaySta.getMileage() * fuel) / PoisitionConstant.KM100_CONSUMPTION);
				} else if (mileageDaySta.getFuelConsumptionSum() != null && mileageDaySta.getFuelConsumptionSum() > 0){
					//根据油感计算 若百公里油耗超过100 则丢弃（异常数据）
					double oc = (mileageDaySta.getFuelConsumptionSum() * PoisitionConstant.KM100_CONSUMPTION) / mileageDaySta.getMileage();
//					double fuelCpnsumption = mileageDaySta.getFuelConsumptionSum();
					if (oc > PoisitionConstant.L100_OIL || oc < 0) {
						continue;
					}
					mileageDayStas.get(index).setFuelConsumptionSum(mileageDaySta.getFuelConsumptionSum());
				}
			}
		}
		if(overSpeedDayStaDBs.size()>0){
			for(MileageDaySta overSpeedDaySta:overSpeedDayStaDBs){
				Integer index=dateMap.get(overSpeedDaySta.getDay());
				if(index==null) {
					continue;
				}
				mileageDayStas.get(index).setOverSpeedCount(overSpeedDaySta.getOverSpeedCount());
			}
		}

		return mileageDayStas;
	}

	/**
	 *  获取油量统计
	 *  2021-12-06 modify by zzc 与里程回放逻辑保持一致
	 * @param
	 * @return
	 * @Author: saiuna
	 * @date 2020/11/5 17:43
	 */
	private List<MileageDaySta> getMileageDaySta(MileageDto mileageDto, CarDto car) {
		Map<String,Object> params = new HashMap<>();
		params.put("imei", mileageDto.getImei());
		params.put("startTime", mileageDto.getStartTime());
		params.put("endTime", mileageDto.getEndTime());
		List<PositionDto> positionDB = positionDaoService.getByImeiAndTime(mileageDto.getImei(),mileageDto.getStartTime(),mileageDto.getEndTime(), MapConstant.MAP_BAIDU).getData();

		positionDB = HistoryFilterUtil.filterPositionByPointType(positionDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
		List<PositionDto> trackPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car, positionDB, 180L, false);
		List<MileageDaySta> mileageDayStaList = DistanceStaUtil.getMileageDaySta(trackPositions, mileageDto);
		return mileageDayStaList;
	}


	public List<MileageDaySta> overSpeedCountStaByDay(String imei, String startTime, String endTime, Integer timeZoneSecond) {
//		Map<String,Object> params=new HashMap<String,Object>();
//		params.put("imei", imei);
//		params.put("startTime", startTime);
//		params.put("endTime", endTime);
//		params.put("timeZoneSecond", timeZoneSecond);

		return positionDaoService.overSpeedCountStaByDay(imei,startTime,endTime,timeZoneSecond);
	}

}