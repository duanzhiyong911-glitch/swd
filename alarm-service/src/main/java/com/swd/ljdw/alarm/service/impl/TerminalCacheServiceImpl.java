package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.alarm.entity.dto.cache.CarOil;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.po.PathPlanAlarmSwitch;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.service.TreeService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class TerminalCacheServiceImpl implements TerminalCacheService {

	@Autowired
	private RedisUtils redisUtils;
	@Autowired
	private TreeService treeService;
	
	@Override
	public String getLatestAccTime(String imei) {
		// String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE;
		// Object obj = ehcacheService.get(ehKey);
		// if(obj!=null) {
		// 	return (String)obj;
		// }
		String value = redisUtils.hget(RedisConstant.getTerHashId(imei), RedisConstant.TIME_ACC_CHANGE);
		// ehcacheService.put(ehKey, value);
		return value;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String,String> getPreAlarmsTime(String imei) {
		// String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.ALARM_TIME;
		// Object obj = ehcacheService.get(ehKey);
		// if(obj!=null) {
		// 	return (Map<String,String>)obj;
		// }
		String alarmsTime = redisUtils.hget(RedisConstant.getTerHashId(imei),RedisConstant.ALARM_TIME);
		if(StringUtils.isBlank(alarmsTime)) {
			return new HashMap<>();
		}
		Map<String, String> map = JSONObject.parseObject(alarmsTime, new TypeReference<Map<String, String>>() {});
		// ehcacheService.put(ehKey, map);
		return map;
	}

	@Override
	public void updateAlarmTime(String imei, Map<String,String> alarmMap) {
		if(alarmMap==null||alarmMap.size()==0) {
			return;
		}
		// String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.ALARM_TIME;
		// ehcacheService.put(ehKey, alarmMap);
		redisUtils.hset(RedisConstant.getTerHashId(imei),RedisConstant.ALARM_TIME,JSONObject.toJSONString(alarmMap));
	}

	@Override
	public Terminal getTypeByImei(String imei) {
		// String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE;
		// Object obj = ehcacheService.get(ehKey);
		// if(obj!=null) {
		// 	return (Terminal)obj;
		// }
		String type = redisUtils.hget(RedisConstant.getTerHashId(imei),RedisConstant.REDIS_TER_TYPE);
		if(StringUtils.isBlank(type)) {
			return null;
		}
		String[] types = type.split(",");
		Terminal terminal = new Terminal();
		terminal.setImei(imei);
		terminal.setMachineTypeId(Integer.parseInt(types[0]));
		terminal.setWireless(Integer.parseInt(types[1]) == 1);
		// ehcacheService.put(ehKey, terminal);
		return terminal;
	}
	
	@Override
	public String getCmdQueueByImei(String imei) {
		return redisUtils.hget(RedisConstant.getTerHashId(imei),RedisConstant.REDIS_TER_GATE_QUEUE);
	}
	
	@Override
	public Long getCarIdByImei(String imei) {
		Long carId = 0L;
		// String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ID;
		// Object obj = ehcacheService.get(key);
		// if(obj!=null) {
		// 	carId = (Long)obj;
		// }else {
			String carIdStr = redisUtils.hget(RedisConstant.getTerHashId(imei),RedisConstant.REDIS_TER_ID);
			carId = Long.parseLong(carIdStr);
			// ehcacheService.put(key, carId);
		// }
		return carId;
	}
	
	// @Override
	// //web删除车辆
	// public void delCacheByImei(String imei) {
	// 	List<Object> keys = new ArrayList<>();
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ID);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_CAR_FENCE);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STOP_DB);
	// 	String oilKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL;
	// 	keys.add(oilKey);
	// 	keys.add(oilKey+"1");
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ALARM);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ACTIVE_TIME);
	// 	keys.add(RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STEAL_OIL_POINT);
	// 	ehcacheService.removeBatch(keys);
	//
	// 	List<String> imeis = new ArrayList<>();
	// 	imeis.add(imei);
	// 	ehcacheService.removeBatchTreeCache(imeis);
	// }

	@Override
	public CarOil getCarOilByGrade(String imei, Integer grade) {
		String gradeStr = grade==0?"":grade+"";
		// String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL+gradeStr;
		// CarOil carOil = (CarOil)ehcacheService.get(ehKey);
		// if(null!=carOil&&null!=carOil.getCarId()) {
		// 	return carOil;
		// }
		// if(null!=carOil&&null==carOil.getCarId()) {
		// 	return null;
		// }
		
		String carOilStr = redisUtils.hget(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_OIL+gradeStr);
		if(StringUtils.isBlank(carOilStr)) {
			// ehcacheService.put(ehKey, new CarOil());
			return null;
		}
		CarOil carOil = JSONObject.parseObject(carOilStr, CarOil.class);
		// ehcacheService.put(ehKey, carOil);
		return carOil;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public Map<Integer,CarAlarmSwitch> getCarAlarmSwitch(String imei) {
		// String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_ALARM;
		// Object obj = ehcacheService.get(key);
		// if(obj!=null) {
		// 	return (Map<Integer,CarAlarmSwitch>)obj;
		// }
		Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = getCarAlarmSwitchMapInRedis(imei);
		// ehcacheService.put(key, carAlarmSwitchMap);
		return carAlarmSwitchMap;
	}

	private Map<Integer, CarAlarmSwitch> getCarAlarmSwitchMapInRedis(String imei) {
		String terHashId = RedisConstant.getTerHashId(imei);
		Map<String, String> map = redisUtils.hmget(terHashId, Arrays.asList(RedisConstant.REDIS_TER_ALARM, RedisConstant.REDIS_TER_TYPE, RedisConstant.REDIS_TER_ID));
		String carSwitchesString = map.get(RedisConstant.REDIS_TER_ALARM);
		String type = map.get(RedisConstant.REDIS_TER_TYPE);
		String carId = map.get(RedisConstant.REDIS_TER_ID);

		List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
		if(StringUtils.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
			carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
		}
		Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = CarAlarmSwitchConstant.getDefaultMap(Integer.parseInt(type.split(",")[0]), Long.parseLong(carId));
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
		// List<Long> userIds = (List<Long>)ehcacheService.getTreeCache(imei);
		// if(userIds!=null&&userIds.size()>0) {
		// 	return userIds;
		// }
		Long carId = getCarIdByImei(imei);
		List<Long> userIds = treeService.getNodeParentList(carId);
		// ehcacheService.putTreeCache(imei, userIds);
		return userIds;
	}

	@Override
	public boolean isBatteryBreakOccur(String imei) {
		String occur = redisUtils.hget(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_BATTERY_BREAK_OCCUR);
		return Objects.nonNull(occur);
	}

	@Override
	public boolean isPowerLackOccur(String imei) {
		String occur = redisUtils.hget(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_POWER_LACK_OCCUR);
		return Objects.nonNull(occur);
	}

	@Override
	public void updateBatteryBreakOccur(String imei, String flag) {
		if (Objects.nonNull(flag)) {
			redisUtils.hset(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_BATTERY_BREAK_OCCUR, flag);
		} else {
			redisUtils.hdel(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_BATTERY_BREAK_OCCUR);
		}
	}

	@Override
	public void updatePowerLackOccur(String imei, String flag) {
		if (Objects.nonNull(flag)) {
			redisUtils.hset(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_POWER_LACK_OCCUR, flag);
		} else {
			redisUtils.hdel(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_POWER_LACK_OCCUR);
		}
	}

	@Override
	public List<PathPlanAlarmSwitch> getPathPlanAlarmSwitchByCarId(Long carId) {
		Map<String, String> map = new HashMap<>(8);
		List<String> switchIdList = new LinkedList<>();
		try (Cursor<Map.Entry<String, String>> cursor = redisUtils.hscan(RedisConstant.CAR_PATH_PLAN_ALARM + carId, RedisConstant.SCAN_100)) {
			while (cursor.hasNext()) {
				Map.Entry<String, String> keyValue = cursor.next();
				map.put(keyValue.getKey(), keyValue.getValue());
				switchIdList.add(keyValue.getKey());
			}
		} catch (IOException e) {
            log.error("获取路径规划开关列表失败", e);
        }
        List<PathPlanAlarmSwitch> pathPlanAlarmSwitchList = new ArrayList<>(switchIdList.size());
		for (String pathPlanAlarmSwitch : redisUtils.hmget(RedisConstant.PATH_PLAN_ALARM, switchIdList).values()){
			if (StringUtils.isBlank(pathPlanAlarmSwitch)) {
				continue;
			}
			PathPlanAlarmSwitch pathPlanAlarmSwitchPojo = JSON.parseObject(pathPlanAlarmSwitch, PathPlanAlarmSwitch.class);
			String lastAlarmTime = map.get(Objects.toString(pathPlanAlarmSwitchPojo.getId()));
			pathPlanAlarmSwitchPojo.setLastAlarmTime(lastAlarmTime);
			pathPlanAlarmSwitchList.add(pathPlanAlarmSwitchPojo);
		}
		return pathPlanAlarmSwitchList;
	}

	@Override
	public void updatePathPlanAlarmLastTime(Long carId, Long switchId, String lastAlarmTime) {
		redisUtils.hset(RedisConstant.CAR_PATH_PLAN_ALARM + carId, Objects.toString(switchId), lastAlarmTime);
	}

	@Override
	public Integer getOilDetectMethod(String imei) {
		CarOil carOilByGrade = getCarOilByGrade(imei, 0);
		return Optional.ofNullable(carOilByGrade)
				.map(CarOil::getDetectMethod)
				.orElse(0); // 默认电容式
	}

	@Override
	public Pair<BigDecimal, LocalDateTime> getStealPoint(String imei, Integer fuelTankType) {
		String redisKey = RedisConstant.getTerHashId(imei);
		String oilPointKey = RedisConstant.REDIS_TER_STEAL_OIL_POINT + ":" + fuelTankType;
		String stealPointStr = redisUtils.hget(redisKey, oilPointKey);
		if (StringUtils.isBlank(stealPointStr)) {
			return null;
		}
		String[] split = stealPointStr.split(",");
		Pair<BigDecimal, LocalDateTime> stealPoint = Pair.of(new BigDecimal(split[0]), LocalDateTime.parse(split[1], DateTimeUtil.FULL_DATE_TIME_FORMATTER));
		return stealPoint;
	}

	@Override
	public void clearStealPoint(String imei, Integer fuelTankType) {
		String redisKey = RedisConstant.getTerHashId(imei);
		String oilPointKey = RedisConstant.REDIS_TER_STEAL_OIL_POINT + ":" + fuelTankType;
		String oilAlarmKey = RedisConstant.REDIS_TER_STEAL_OIL_ALARM + ":" + fuelTankType;
		redisUtils.hdel(redisKey, oilPointKey, oilAlarmKey);
	}


	@Override
	public void setStealPoint(String imei, BigDecimal oil, LocalDateTime pointTime, Integer fuelTankType) {
		String redisKey = RedisConstant.getTerHashId(imei);
		String oilPointKey = RedisConstant.REDIS_TER_STEAL_OIL_POINT + ":" + fuelTankType;
		redisUtils.hset(redisKey, oilPointKey, oil.toPlainString() + "," + pointTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER));
	}
	
	@Override
	public String getStealAlarm(String imei, Integer fuelTankType) {
		String redisKey = RedisConstant.getTerHashId(imei);
		String oilAlarmKey = RedisConstant.REDIS_TER_STEAL_OIL_ALARM + ":" + fuelTankType;
		String stealAlarmStr = redisUtils.hget(redisKey, oilAlarmKey);
		if (StringUtil.isBlank(stealAlarmStr)) {
			return null;
		}
		return stealAlarmStr;
	}
	
	@Override
	public void setStealAlarm(String imei, Integer fuelTankType) {
		String redisKey = RedisConstant.getTerHashId(imei);
		String oilAlarmKey = RedisConstant.REDIS_TER_STEAL_OIL_ALARM + ":" + fuelTankType;
		redisUtils.hset(redisKey, oilAlarmKey, "1");
	}

	@Override
	public void  updateLatestAccTime(String imei, String time, String accState) {
		String value = time+","+accState;
		// String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.TIME_ACC_CHANGE;
		redisUtils.hset(RedisConstant.getTerHashId(imei), RedisConstant.TIME_ACC_CHANGE, value);
		// ehcacheService.put(ehKey, value);
	}
}
