package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.constant.EhcacheConstant;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.EhcacheService;
import com.swd.ljdw.alarm.service.PositionRedisService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.PositionUtil;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PositionRedisServiceImpl implements PositionRedisService {

	@Autowired
	private RedisUtils redisUtils;
	@Autowired
	private EhcacheService ehcacheService;
//	@Override
//	public PositionDto getPrePosition(String imei) {
//		// String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS;
//		// Object obj = ehcacheService.get(key);
//		// if(obj!=null) {
//		// 	return (PositionDto)obj;
//		// }
//		String prePosStr = redisUtils.hget(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
//		if(StringUtils.isBlank(prePosStr)) {
//			return null;
//		}
//		PositionDto pos = JSONObject.parseObject(prePosStr, PositionDto.class);
//		try {
//			Long longTime = Long.parseLong(pos.getPointDt());
//			pos.setPointDt(DateTimeUtil.getUTCTime(longTime));
//			//新网关-->旧网关-->新网关，避免异常
//			pos.setLongTime(longTime);
//			pos.setExDataMap(PositionUtil.exDataString2Map(pos.getExData()));
//		} catch (Exception e) {
//			log.error("前一次定位解析异常删除定位{}", pos, e);
//			redisUtils.del(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
//			return null;
//		}
//		// ehcacheService.put(key, pos);
//		return pos;
//	}

	public PositionDto getPrePosition(String imei) {
		String key = RedisConstant.ALARM_IMEI_POSITION+imei+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LOCATION_LAST_POS;
		Object obj = ehcacheService.get(key);
		if(obj!=null) {
			return (PositionDto) obj;
		}
		String prePosStr = redisUtils.hget(RedisConstant.ALARM_IMEI_POSITION+imei, RedisConstant.REDIS_TER_LOCATION_LAST_POS);
		if(CharSequenceUtil.isBlank(prePosStr)) {
			return null;
		}
		PositionDto pos = JSONObject.parseObject(prePosStr, PositionDto.class);
		try {
			Long longTime = Long.parseLong(pos.getPointDt());
			pos.setPointDt(com.swd.ljdw.commons.util.DateTimeUtil.getUTCNowTime(longTime));
			//新网关-->旧网关-->新网关，避免异常
			pos.setLongTime(longTime);
			pos.setExDataMap(PositionUtil.exDataString2Map(pos.getExData()));
		} catch (Exception e) {
			log.error("前一次定位解析异常删除定位{}，异常{}", pos, e);
			redisUtils.del(RedisConstant.ALARM_IMEI_POSITION+imei, RedisConstant.REDIS_TER_LOCATION_LAST_POS);
			return null;
		}
		ehcacheService.put(key, pos);
		return pos;
	}

	@Override
	public PositionDto getBluetoothPrePosition(String imei, String mac) {
		String prePosStr = redisUtils.hget(RedisConstant.getBluetoothTerKey(imei), mac);
		if (StringUtils.isBlank(prePosStr)) {
			return null;
		}
		PositionDto pos = JSONObject.parseObject(prePosStr, PositionDto.class);
		try {
			Long longTime = Long.parseLong(pos.getPointDt());
			pos.setPointDt(DateTimeUtil.getUTCTime(longTime));
			pos.setLongTime(longTime);
			pos.setExDataMap(PositionUtil.exDataString2Map(pos.getExData()));
		} catch (Exception e) {
			log.error("前一次定位解析异常删除定位{}", pos, e);
			redisUtils.del(RedisConstant.getBluetoothTerKey(imei), mac);
			return null;
		}
		return pos;
	}

	@Override
	public void modifyLatestPosition(PositionDto position) {
		ehcacheService.put(RedisConstant.ALARM_IMEI_POSITION+position.getImei()+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LOCATION_LAST_POS, position);

		PositionDto posRedis = new PositionDto();
		BeanUtils.copyProperties(position, posRedis);
		//兼容旧网关的格式
		posRedis.setPointDt(position.getLongTime().toString());
		posRedis.setRedisPointDt(position.getPointDt());
		redisUtils.hset(RedisConstant.ALARM_IMEI_POSITION+position.getImei(), RedisConstant.REDIS_TER_LOCATION_LAST_POS, JSONObject.toJSONString(posRedis));
	}
//	@Override
//	public void modifyLatestPosition(PositionDto position) {
//		// ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD+position.getImei()+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS, position);
//
//		PositionDto posRedis = new PositionDto();
//		BeanUtils.copyProperties(position, posRedis);
//		//兼容旧网关的格式
//		posRedis.setPointDt(position.getLongTime().toString());
//		posRedis.setRedisPointDt(position.getPointDt());
//		redisUtils.hset(RedisConstant.getTerHashId(position.getImei()), RedisConstant.REDIS_TER_LAST_POS, JSONObject.toJSONString(posRedis));
//	}

	@Override
	public void modifyBluetoothLatestPosition(PositionDto position, String mac, String bizType) {
		PositionDto posRedis = new PositionDto();
		BeanUtils.copyProperties(position, posRedis);
		posRedis.setPointDt(position.getLongTime().toString());
		posRedis.setRedisPointDt(position.getPointDt());
		redisUtils.hset(RedisConstant.getBluetoothTerKey(position.getImei()), RedisConstant.getRedisTerBluetoothLastPos(mac, bizType), JSONObject.toJSONString(posRedis));
	}

	@Override
	public void addHistoryPosition(PositionDto position) {
		redisUtils.lSet(RedisConstant.POSITION_HIS_CACHE, JSONObject.toJSONString(position));
	}

	@Override
	public void modifyPunchInPosChangeStatus(PositionDto position, String status) {
		// ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.PUNCH_IN_POS_NEED_CHANGE, status);

		redisUtils.hset(RedisConstant.getTerHashId(position.getImei()), RedisConstant.PUNCH_IN_POS_NEED_CHANGE, status);
	}

	@Override
	public String getPunchInPosChangeStatus(PositionDto position) {
		// Object status = ehcacheService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.PUNCH_IN_POS_NEED_CHANGE);
		// if (status != null) {
		// 	return (String) status;
		// }
		return redisUtils.hget(RedisConstant.getTerHashId(position.getImei()), RedisConstant.PUNCH_IN_POS_NEED_CHANGE);
	}

	@Override
	public boolean hitPushTwImeiList(PositionDto position) {
		String redisList = redisUtils.get(RedisConstant.CAR_INFO_PUSH_TO_TW_LIST);
		if (StringUtils.isBlank(redisList)) {
			return false;
		}
		List<String> imeiList = JSONArray.parseArray(redisList, String.class);
		if (imeiList == null || imeiList.size() <= 0) {
			return false;
		}
		//ehcacheService.put(RedisConstant.CAR_INFO_PUSH_TO_TW_LIST, JSONArray.toJSONString(imeiList));
		return imeiList.contains(position.getImei());
	}

	@Override
	public void modifyPosChargingStatus(PositionDto position, String status) {
		// ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.CHARGING_STATUS, status);
		redisUtils.hset(RedisConstant.getTerHashId(position.getImei()), RedisConstant.CHARGING_STATUS, status);
	}

	@Override
	public String getPosChargingStatus(PositionDto position) {
		// Object status = ehcacheService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.CHARGING_STATUS);
		// if (Objects.nonNull(status)) {
		// 	return (String) status;
		// }
		return redisUtils.hget(RedisConstant.getTerHashId(position.getImei()), RedisConstant.CHARGING_STATUS);
	}

}
