package com.swd.ljdw.location.consumer.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.consumer.EhcacheConstant;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.feign.dto.CarOilDto;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
@Slf4j
@Service("terminalCacheService")  
public class TerminalCacheServiceImpl implements TerminalCacheService{

	@Autowired
	private RedisService redisService;
	@Autowired
	private EhcacheService ehcacheService;

	@Override
	public Long getLatestStopTime(String imei) {
		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STOP;
		Object time = ehcacheService.get(ehKey);
		if(time!=null) {
			return (Long)time;
		}
		String lastStopTime = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_STOP);
		if(CharSequenceUtil.isBlank(lastStopTime)) {
			return null;
		}
		Long longTime = Long.parseLong(lastStopTime);
		ehcacheService.put(ehKey, longTime);
		return longTime;
	}

	@Override
	public void updateLatestStopTime(String imei, Long longTime) {
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_STOP, longTime.toString());
		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_STOP;
		ehcacheService.put(ehKey, longTime);
	}

	@Override
	public Integer getLatestCarStatus(String imei) {
		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_RUN;
		Object carStatusObj = ehcacheService.get(ehKey);
		if(carStatusObj!=null) {
			return (Integer)carStatusObj;
		}
		String carStatusStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_RUN);
		if(CharSequenceUtil.isBlank(carStatusStr)) {
			return null;
		}
		Integer carStatus = Integer.parseInt(carStatusStr);
		ehcacheService.put(ehKey, carStatus);
		return carStatus;
	}

	@Override
	public void updateLatestCarStatus(String imei, Integer carStatus) {
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_RUN, String.valueOf(carStatus));

		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_RUN;
		ehcacheService.put(ehKey, carStatus);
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

		if (CharSequenceUtil.isBlank(accState)){
			return;
		}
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


	@Override
	public Terminal getTypeByImei(String imei) {
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_TYPE;
//		Object obj = ehcacheService.get(ehKey);
//		if(obj!=null) {
//			return (Terminal)obj;
//		}
		String type = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei,RedisConstant.REDIS_TER_TYPE);
		if(CharSequenceUtil.isBlank(type)) {
			return null;
		}

		String[] types = type.split(",");
		Terminal terminal = new Terminal();
		terminal.setImei(imei);
		terminal.setMachineTypeId(CarUtils.getMachineType(type));
		terminal.setWireless(CarUtils.checkWireless(type)?true:false);
//		ehcacheService.put(ehKey, terminal);
		return terminal;
	}

	@Override
	public CarOilDto getCarOilByGrade(String imei, Integer grade) {
		String gradeStr = grade==0?"":grade+"";
//		String ehKey = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_OIL+gradeStr;
//		CarOilDto carOil = (CarOilDto)ehcacheService.get(ehKey);
//		if(null!=carOil&&null!=carOil.getCarId()) {
//			return carOil;
//		}
//		if(null!=carOil&&null==carOil.getCarId()) {
//			return null;
//		}
		
		String carOilStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_OIL+gradeStr);
		if(CharSequenceUtil.isBlank(carOilStr)) {
//			ehcacheService.put(ehKey, new CarOilDto());
			return null;
		}
		CarOilDto carOil = JSONObject.parseObject(carOilStr, CarOilDto.class);
//		ehcacheService.put(ehKey, carOil);
		return carOil;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Map<Integer, CarAlarmSwitch> getCarAlarmSwitch(String imei) {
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
		if(CharSequenceUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
			carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
		}

        Map<Integer,CarAlarmSwitch> carAlarmSwitchMap = new HashMap<>();
		try {
            carAlarmSwitchMap = CarAlarmSwitchConstant.getDefaultMap(Integer.parseInt(type.split(",")[0]), Long.parseLong(carId));
        } catch (Exception e) {
			log.error("imei:{} 获取车辆告警开关异常，请确认是否存在脏数据", imei);
        }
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

	@Override
	public List<String> getExcludeCellIds(String imei) {
		String cellIds = redisService.get(RedisConstant.EXCLUDE_CELL_ID, imei);
		if (CharSequenceUtil.isBlank(cellIds)) {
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
	public String getConsumeSwitchSignal(String imei) {
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CONSUME_SWITCH_SIGNAL);
	}
}
