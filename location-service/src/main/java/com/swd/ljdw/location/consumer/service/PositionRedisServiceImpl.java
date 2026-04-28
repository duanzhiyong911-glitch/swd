package com.swd.ljdw.location.consumer.service;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.consumer.EhcacheConstant;
import com.swd.ljdw.location.consumer.util.PositionUtil;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service("positionRedisService")
@Slf4j
public class PositionRedisServiceImpl implements PositionRedisService{

	@Autowired
	private RedisService redisService;

	@Autowired
	private EhcacheService ehcacheService;


	@Override
	public GwPosition getPrePosition(String imei) {
		// String key = RedisConstant.TERMINAL_IMEI_HEAD+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS;
		// Object obj = ehcacheService.get(key);
		// if(obj!=null) {
		// 	return (PositionDto)obj;
		// }
		String prePosStr = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
		if(StrUtil.isBlank(prePosStr)) {
			return null;
		}
		GwPosition pos = JSONObject.parseObject(prePosStr, GwPosition.class);
		try {
			Long longTime = Long.parseLong(pos.getPointDt());
			pos.setPointDt(com.swd.ljdw.commons.util.DateTimeUtil.getUTCNowTime(longTime));
			//新网关-->旧网关-->新网关，避免异常
			pos.setLongTime(longTime);
			pos.setExDataMap(PositionUtil.exDataString2Map(pos.getExData()));
		} catch (Exception e) {
			log.error("前一次定位解析异常删除定位{}", pos, e);
			redisService.del(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
			return null;
		}
		// ehcacheService.put(key, pos);
		return pos;
	}

//	@Override
//	public GwPosition getPrePosition(String imei) {
//		String key = RedisConstant.LOCATION_IMEI_POSITION+imei+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LOCATION_LAST_POS;
//		Object obj = ehcacheService.get(key);
//		if(obj!=null) {
//			return (GwPosition) obj;
//		}
//		String prePosStr = redisService.get(RedisConstant.LOCATION_IMEI_POSITION+imei, RedisConstant.REDIS_TER_LOCATION_LAST_POS);
//		if(CharSequenceUtil.isBlank(prePosStr)) {
//			return null;
//		}
//		GwPosition pos = JSONObject.parseObject(prePosStr, GwPosition.class);
//		try {
//			Long longTime = Long.parseLong(pos.getPointDt());
//			pos.setPointDt(DateTimeUtil.getUTCNowTime(longTime));
//			//新网关-->旧网关-->新网关，避免异常
//			pos.setLongTime(longTime);
//			pos.setExDataMap(PositionUtil.exDataString2Map(pos.getExData()));
//		} catch (Exception e) {
//			log.error("前一次定位解析异常删除定位{}，异常{}", pos, e);
//			redisService.del(RedisConstant.LOCATION_IMEI_POSITION+imei, RedisConstant.REDIS_TER_LOCATION_LAST_POS);
//			return null;
//		}
//		ehcacheService.put(key, pos);
//		return pos;
//	}


	@Override
	public void modifyLatestPosition(GwPosition position) {
		// ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD+position.getImei()+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS, position);

		GwPosition posRedis = new GwPosition();
		BeanUtils.copyProperties(position, posRedis);
		//兼容旧网关的格式
		posRedis.setPointDt(position.getLongTime().toString());
		posRedis.setRedisPointDt(position.getPointDt());
		redisService.set(RedisConstant.getTerHashId(position.getImei()), RedisConstant.REDIS_TER_LAST_POS, JSONObject.toJSONString(posRedis));
	}
//	@Override
//	public void modifyLatestPosition(GwPosition position) {
//		ehcacheService.put(RedisConstant.LOCATION_IMEI_POSITION+position.getImei()+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LOCATION_LAST_POS, position);
//
//		GwPosition posRedis = new GwPosition();
//		BeanUtils.copyProperties(position, posRedis);
//		//兼容旧网关的格式
//		posRedis.setPointDt(position.getLongTime().toString());
//		posRedis.setRedisPointDt(position.getPointDt());
//		redisService.set(RedisConstant.LOCATION_IMEI_POSITION+position.getImei(), RedisConstant.REDIS_TER_LOCATION_LAST_POS, JSONObject.toJSONString(posRedis));
//	}
	
	@Override
	public void addHistoryPosition(GwPosition position) {
		redisService.addToList(RedisConstant.POSITION_HIS_CACHE, JSONObject.toJSONString(position));
	}
	
	@Override
	public <T> List<T> getAndDelHisCache(String cacheKey, String batchKey, Class<T> clazz){
		List<String> listStr = redisService.popLeftBatch(cacheKey);
		if(listStr==null||listStr.size()==0) {
			return new ArrayList<>(0);
		}
		//删除,更新数量、时间戳
//		redisService.delList(cacheKey);
		redisService.set(batchKey, RedisConstant.BATCH_SIZE, "0");
		redisService.set(batchKey, RedisConstant.BATCH_TIME, System.currentTimeMillis()+"");
		
		List<T> list = new ArrayList<>(listStr.size());
		for(String str:listStr) {
			list.add(JSONObject.parseObject(str,clazz));
		}
		return list;
	}

	@Override
	public void modifyPunchInPosChangeStatus(GwPosition position, String status) {
		ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.PUNCH_IN_POS_NEED_CHANGE, status);

		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.PUNCH_IN_POS_NEED_CHANGE, status);
	}

	@Override
	public String getPunchInPosChangeStatus(GwPosition position) {
		Object status = ehcacheService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.PUNCH_IN_POS_NEED_CHANGE);
		if (status != null) {
			return (String) status;
		}
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.PUNCH_IN_POS_NEED_CHANGE);
	}

	@Override
	public boolean hitPushTwImeiList(GwPosition position) {
		/*Object imeis = ehcacheService.get(RedisConstant.CAR_INFO_PUSH_TO_TW_LIST);
		if (imeis != null) {
			List<String> cacheList = JSONArray.parseArray((String) imeis, String.class);
			return cacheList.contains(position.getImei());
		}*/
		String redisList = redisService.get(RedisConstant.CAR_INFO_PUSH_TO_TW_LIST);
		if (CharSequenceUtil.isBlank(redisList)) {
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
	public void modifyPosChargingStatus(GwPosition position, String status) {
		ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.CHARGING_STATUS, status);
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CHARGING_STATUS, status);
	}

	@Override
	public String getPosChargingStatus(GwPosition position) {
		Object status = ehcacheService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei() + "#" + RedisConstant.CHARGING_STATUS);
		if (Objects.nonNull(status)) {
			return (String) status;
		}
		return redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CHARGING_STATUS);
	}

}
