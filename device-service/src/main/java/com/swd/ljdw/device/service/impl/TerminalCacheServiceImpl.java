package com.swd.ljdw.device.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.FuelTankTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.EhcacheConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.CarOil;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.device.entity.pojo.Terminal;
import com.swd.ljdw.device.service.EhcacheService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.TerminalCacheService;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service("terminalCacheService")  
public class TerminalCacheServiceImpl implements TerminalCacheService {

	@Autowired
	private RedisService redisService;
	@Autowired
	private EhcacheService ehcacheService;
	@Autowired
	private TreeRestructionService treeService;

	@Override
	public Long getLatestStopTime(String imei) {
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STOP;
//		Object time = ehcacheService.get(ehKey);
//		if(time!=null) {
//			return (Long)time;
//		}
		String lastStopTime = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_STOP);
		if(StringUtil.isBlank(lastStopTime)) {
			return null;
		}
		Long longTime = Long.parseLong(lastStopTime);
//		ehcacheService.put(ehKey, longTime);
		return longTime;
	}

	@Override
	public void updateLatestStopTime(String imei, Long longTime) {
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_STOP, longTime.toString());

//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STOP;
//		ehcacheService.put(ehKey, longTime);
	}

	@Override
	public Integer getLatestCarStatus(String imei) {
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_RUN;
//		Object carStatusObj = ehcacheService.get(ehKey);
//		if(carStatusObj!=null) {
//			return (Integer)carStatusObj;
//		}
		String carStatusStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_RUN);
		if(StringUtil.isBlank(carStatusStr)) {
			return null;
		}
		Integer carStatus = Integer.parseInt(carStatusStr);
//		ehcacheService.put(ehKey, carStatus);
		return carStatus;
	}

	@Override
	public void updateLatestCarStatus(String imei, Integer carStatus) {
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_RUN, String.valueOf(carStatus));

//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_RUN;
//		ehcacheService.put(ehKey, carStatus);
	}
	
	@Override
	public String getLatestAccTime(String imei) {
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE;
//		Object obj = ehcacheService.get(ehKey);
//		if(obj!=null) {
//			return (String)obj;
//		}
		String value = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.TIME_ACC_CHANGE);
//		ehcacheService.put(ehKey, value);
		return value;
	}
	
	@Override
	public void updateLatestAccTime(String imei, String time, String accState) {
		String value = time+","+accState;
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE;
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.TIME_ACC_CHANGE, value);
//		ehcacheService.put(ehKey, value);
	}

	@Override
	public void deleteAccTime(String imei){
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE;
//		ehcacheService.put(ehKey, null);
		redisService.del(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.TIME_ACC_CHANGE);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Map<String,String> getPreAlarmsTime(String imei) {
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.ALARM_TIME;
//		Object obj = ehcacheService.get(ehKey);
//		if(obj!=null) {
//			return (Map<String,String>)obj;
//		}
		String alarmsTime =redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.ALARM_TIME);
		if(StringUtil.isBlank(alarmsTime)) {
			return new HashMap<>();
		}
		Map<String, String> map = JSONObject.parseObject(alarmsTime, new TypeReference<Map<String, String>>() {});
//		ehcacheService.put(ehKey, map);
		return map;
	}

	@Override
	public void updateAlarmTime(String imei, Map<String,String> alarmMap) {
		if(alarmMap==null||alarmMap.size()==0) {
			return;
		}
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.ALARM_TIME;
//		ehcacheService.put(ehKey, alarmMap);
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.ALARM_TIME,JSONObject.toJSONString(alarmMap));
	}

	@Override
	public Terminal getTypeByImei(String imei) {
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE;
//		Object obj = ehcacheService.get(ehKey);
//		if(obj!=null) {
//			return (Terminal)obj;
//		}
		String type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_TYPE);
		if(StringUtil.isBlank(type)) {
			return null;
		}
		String[] types = type.split(",");
		Terminal terminal = new Terminal();
		terminal.setImei(imei);
		terminal.setMachineTypeId(Integer.parseInt(types[0]));
		terminal.setWireless(Integer.parseInt(types[1])==1?true:false);
//		ehcacheService.put(ehKey, terminal);
		return terminal;
	}
	
	@Override
	public String getCmdQueueByImei(String imei) {
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_GATE_QUEUE);
	}

	
	@Override
	public void updateIccidAndSim(CarDto car) {
		String imei = car.getImei();
		String iccid = car.getIccid();
		String sim = car.getSimNO();
		String terHashId = RedisConstant.getTerHashId(imei);
		if(StringUtil.isNotBlank(sim)) {
			redisService.set(terHashId, RedisConstant.REDIS_TER_SIM, sim);
		}
		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ICCID;
		ehcacheService.put(ehKey, iccid);
		redisService.set(terHashId, RedisConstant.REDIS_TER_ICCID, iccid);
	}

	@Override
	public String getIccIdByImei(String imei) {
		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ICCID;
		Object obj = ehcacheService.get(key);
		if (obj != null) {
			return (String) obj;
		}
		String iccIdStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ICCID);
		if (Objects.isNull(iccIdStr)) {
			return null;
		}
		ehcacheService.put(key, iccIdStr);
		return iccIdStr;
	}
	
	@Override
	public Long getCarIdByImei(String imei) {
		Long carId = 0L;
//		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ID;
//		Object obj = ehcacheService.get(key);
//		if(obj!=null) {
//			carId = (Long)obj;
//		}else {
			String carIdStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_ID);
			carId = Long.parseLong(carIdStr);
//			ehcacheService.put(key, carId);
//		}
		return carId;
	}
	
	@Override
	//web删除车辆
	public void delCacheByImei(String imei) {
//		List<Object> keys = new ArrayList<>();
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ID);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_CAR_FENCE);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STOP_DB);
//		String oilKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL;
//		keys.add(oilKey);
//		keys.add(oilKey+"1");
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ALARM);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ACTIVE_TIME);
//		keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STEAL_OIL_POINT);
//		ehcacheService.removeBatch(keys);
//
//		List<String> imeis = new ArrayList<>();
//		imeis.add(imei);
//		ehcacheService.removeBatchTreeCache(imeis);
	}
	
	@Override
	public void updateCarAlarmSwitch(String imei) {
//		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ALARM;
//		ehcacheService.remove(key);
		tryDelAlarmRelInfo(imei);
	}

	private void tryDelAlarmRelInfo(String imei) {
		Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = getCarAlarmSwitchMapInRedis(imei);
		tryDelOilChangeAlarmRelInfo(imei, carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OIL_CHANGE));
	}

	private void tryDelOilChangeAlarmRelInfo(String imei, CarAlarmSwitch carAlarmSwitch) {
		Boolean isOpen = Optional.ofNullable(carAlarmSwitch)
				.map(CarAlarmSwitch::getIsOpen)
				.orElse(false);
		if (!isOpen) {
			// make sure without steal point
			clearStealPoint(imei, FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
			clearStealPoint(imei, FuelTankTypeEnum.DROP_TANKS.getType());
		}
	}

	@Override
	public CarOil getCarOilByGrade(String imei, Integer grade) {
		String gradeStr = grade==0?"":grade+"";
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL+gradeStr;
//		CarOil carOil = (CarOil)ehcacheService.get(ehKey);
//		if(null!=carOil&&null!=carOil.getCarId()) {
//			return carOil;
//		}
//		if(null!=carOil&&null==carOil.getCarId()) {
//			return null;
//		}
		
		String carOilStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_OIL+gradeStr);
		if(StringUtil.isBlank(carOilStr)) {
//			ehcacheService.put(ehKey, new CarOil());
			return null;
		}
		CarOil carOil = JSONObject.parseObject(carOilStr, CarOil.class);
//		ehcacheService.put(ehKey, carOil);
		return carOil;
	}
	
	@Override
	public void delCarOil(String imei, CarOil carOil) {
//		String grade = carOil.getOilTankGrade()==0?"":(carOil.getOilTankGrade()+"");
//		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL+grade;
//		ehcacheService.remove(key);
	}
	
	@Override
	public void updateCarOil(String imei, CarOil carOil) {
//		String grade = carOil.getOilTankGrade()==0?"":(carOil.getOilTankGrade()+"");
//		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL+grade;
//		ehcacheService.remove(key);
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public Map<Integer,CarAlarmSwitch> getCarAlarmSwitch(String imei) {
//		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ALARM;
//		Object obj = ehcacheService.get(key);
//		if(obj!=null) {
//			return (Map<Integer,CarAlarmSwitch>)obj;
//		}
		Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = getCarAlarmSwitchMapInRedis(imei);
//		ehcacheService.put(key, carAlarmSwitchMap);
		return carAlarmSwitchMap;
	}

	private Map<Integer, CarAlarmSwitch> getCarAlarmSwitchMapInRedis(String imei) {
		String terHashId = RedisConstant.getTerHashId(imei);
		Map<String, String> map = redisService.hmget(terHashId, Arrays.asList(RedisConstant.REDIS_TER_ALARM, RedisConstant.REDIS_TER_TYPE, RedisConstant.REDIS_TER_ID));
		String carSwitchesString = map.get(RedisConstant.REDIS_TER_ALARM);
		String type = map.get(RedisConstant.REDIS_TER_TYPE);
		String carId = map.get(RedisConstant.REDIS_TER_ID);

		List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
		if(StringUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
			carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
		}

		Map<Integer,CarAlarmSwitch> carAlarmSwitchMap = CarAlarmSwitchConstant.getDefaultMap(Integer.parseInt(type.split(",")[0]), Long.parseLong(carId));
		//用户自定义值
		for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
			carAlarmSwitchMap.put(carAlarmSwitch.getType(), carAlarmSwitch);
			if(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.equals(carAlarmSwitch.getType())
					&& StringUtils.isNotBlank(carAlarmSwitch.getValue())){
				carAlarmSwitch.setValue(Integer.parseInt(carAlarmSwitch.getValue()) / 3600 + "");
			}
		}
		return carAlarmSwitchMap;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<Long> getNodeParentList(String imei){
		List<Long> userIds = new ArrayList<>();
//		List<Long> userIds = (List<Long>)ehcacheService.getTreeCache(imei);
//		if(userIds!=null&&userIds.size()>0) {
//			return userIds;
//		}
		Long carId = getCarIdByImei(imei);
		userIds = treeService.getNodeParentList(carId);
//		ehcacheService.putTreeCache(imei, userIds);
		return userIds;
	}

	@Override
	public List<String> getExcludeCellIds(String imei) {
		String cellIds = redisService.get(RedisConstant.EXCLUDE_CELL_ID, imei);
		if (StringUtil.isBlank(cellIds)) {
			return null;
		}
		return JSONArray.parseArray(cellIds, String.class);
	}

	@Override
	public Date getActiveTimeByImei(String imei) {
//		String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ACTIVE_TIME;
//		Object obj = ehcacheService.get(key);
//		if(obj!=null) {
//			return (Date) obj;
//		}
		String activeTimeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ACTIVE_TIME);
		if (Objects.isNull(activeTimeStr)) {
			return null;
		}
		Date date = DateTimeUtil.StringToDateTime(activeTimeStr);
//		ehcacheService.put(key, date);
		return date;
	}

	@Override
	public boolean isBatteryBreakOccur(String imei) {
		String occur = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_BATTERY_BREAK_OCCUR);
		return Objects.nonNull(occur);
	}

	@Override
	public boolean isPowerLackOccur(String imei) {
		String occur = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_POWER_LACK_OCCUR);
		return Objects.nonNull(occur);
	}

	@Override
	public void updateBatteryBreakOccur(String imei, String flag) {
		if (Objects.nonNull(flag)) {
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_BATTERY_BREAK_OCCUR, flag);
		} else {
			redisService.del(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_BATTERY_BREAK_OCCUR);
		}
	}

	@Override
	public void updatePowerLackOccur(String imei, String flag) {
		if (Objects.nonNull(flag)) {
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_POWER_LACK_OCCUR, flag);
		} else {
			redisService.del(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_POWER_LACK_OCCUR);
		}
	}

//	@Override
//	public List<PathPlanAlarmSwitch> getPathPlanAlarmSwitchByCarId(Long carId) {
//		Map<String, String> map = new HashMap<>(8);
//		List<String> switchIdList = new LinkedList<>();
//		try (Cursor<Map.Entry<String, String>> cursor = redisService.hscan(RedisConstant.CAR_PATH_PLAN_ALARM + carId, RedisConstant.SCAN_100)) {
//			while (cursor.hasNext()) {
//				Map.Entry<String, String> keyValue = cursor.next();
//				map.put(keyValue.getKey(), keyValue.getValue());
//				switchIdList.add(keyValue.getKey());
//			}
//		}
//		List<PathPlanAlarmSwitch> pathPlanAlarmSwitchList = new ArrayList<>(switchIdList.size());
//		for (String pathPlanAlarmSwitch : redisService.hmget(RedisConstant.PATH_PLAN_ALARM, switchIdList)){
//			if (StringUtil.isBlank(pathPlanAlarmSwitch)) {
//				continue;
//			}
//			PathPlanAlarmSwitch pathPlanAlarmSwitchPojo = JSON.parseObject(pathPlanAlarmSwitch, PathPlanAlarmSwitch.class);
//			String lastAlarmTime = map.get(Objects.toString(pathPlanAlarmSwitchPojo.getId()));
//			pathPlanAlarmSwitchPojo.setLastAlarmTime(lastAlarmTime);
//			pathPlanAlarmSwitchList.add(pathPlanAlarmSwitchPojo);
//		}
//		return pathPlanAlarmSwitchList;
//	}

	@Override
	public void updatePathPlanAlarmLastTime(Long carId, Long switchId, String lastAlarmTime) {
		redisService.set(RedisConstant.CAR_PATH_PLAN_ALARM + carId, Objects.toString(switchId), lastAlarmTime);
	}

	@Override
	public Integer getOilDetectMethod(String imei) {
		CarOil carOilByGrade = getCarOilByGrade(imei, 0);
		return Optional.ofNullable(carOilByGrade)
				.map(CarOil::getDetectMethod)
				.orElse(0); // 默认电容式
	}

	@Override
	public Pair<BigDecimal, LocalDateTime> getStealPoint(String imei) {
		String redisKey = RedisConstant.TERMINAL_IMEI_HEAD + imei;
//		String ehcacheKey = redisKey + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_STEAL_OIL_POINT;
//		Object ehcacheObj = ehcacheService.get(ehcacheKey);
//		if (Objects.nonNull(ehcacheObj)) {
			//noinspection unchecked
//			return (Pair<BigDecimal, LocalDateTime>) ehcacheObj;
//		}

		String stealPointStr = redisService.get(redisKey, RedisConstant.REDIS_TER_STEAL_OIL_POINT);
		if (StringUtil.isBlank(stealPointStr)) {
			return null;
		}
		String[] split = stealPointStr.split(",");
		Pair<BigDecimal, LocalDateTime> stealPoint = Pair.of(new BigDecimal(split[0]), LocalDateTime.parse(split[1], DateTimeUtil.FULL_DATE_TIME_FORMATTER));
//		ehcacheService.put(ehcacheKey, stealPoint);
		return stealPoint;
	}

	@Override
	public void clearStealPoint(String imei, Integer fuelTankType) {
		String redisKey = RedisConstant.TERMINAL_IMEI_HEAD + imei;
		String oilPointKey = RedisConstant.REDIS_TER_STEAL_OIL_POINT + ":" + fuelTankType;
		String oilAlarmKey = RedisConstant.REDIS_TER_STEAL_OIL_ALARM + ":" + fuelTankType;
		redisService.hdel(redisKey, Arrays.asList(oilPointKey, oilAlarmKey));
	}


	@Override
	public void setStealPoint(String imei, BigDecimal oil, LocalDateTime pointTime) {
		String redisKey = RedisConstant.TERMINAL_IMEI_HEAD + imei;
//		String ehcacheKey = redisKey + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_STEAL_OIL_POINT;
		redisService.set(redisKey, RedisConstant.REDIS_TER_STEAL_OIL_POINT, oil.toPlainString() + "," + pointTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER));
//		ehcacheService.put(ehcacheKey, Pair.of(oil, pointTime));
	}

	@Override
	public String getConsumeSwitchSignal(String imei) {
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CONSUME_SWITCH_SIGNAL);
	}
}
