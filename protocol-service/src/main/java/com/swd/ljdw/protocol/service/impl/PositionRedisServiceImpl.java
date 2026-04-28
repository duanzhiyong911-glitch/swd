package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.constant.EhcacheConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.PositionLatitude;
import com.swd.ljdw.protocol.service.EhcacheService;
import com.swd.ljdw.protocol.service.PositionRedisService;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.PositionUtil;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("positionRedisService")  
public class PositionRedisServiceImpl implements PositionRedisService {

	@Autowired
	private RedisService redisService;
	@Autowired
	private EhcacheService ehcacheService;
	
	@Override
	public PositionLatitude getPrePositionLatitude(String imei) {
		//先找定位点
		String key = RedisConstant.TERMINAL_IMEI_HEAD_LATITUDE+imei+ EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS;
		Object obj = ehcacheService.get(key);
		if(obj!=null) {
			return (PositionLatitude)obj;
		}
		//redis  找一下
		String prePosLatitude = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.TERMINAL_IMEI_HEAD_LATITUDE);
		if(StringUtil.isBlank(prePosLatitude)) {
			//实在没有  找上一个定位点
			String prePosStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_POS);
			if (StringUtil.isBlank(prePosStr)){
				return null;
			}
			Position pos = JSONObject.parseObject(prePosStr, Position.class);
			PositionLatitude positionLatitude = new PositionLatitude();
			positionLatitude.setLat(pos.getLat());
			positionLatitude.setLon(pos.getLon());
			positionLatitude.setImei(pos.getImei());
			positionLatitude.setLongTime(pos.getLongTime());
			ehcacheService.put(key, positionLatitude);
			return positionLatitude;
		}
		PositionLatitude positionLatitude = null;
		try {
			positionLatitude = JSONObject.parseObject(prePosLatitude, PositionLatitude.class);
		} catch (Exception e) {
			log.error("前一次定位解析异常删除定位{}", positionLatitude, e);
			redisService.del(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.TERMINAL_IMEI_HEAD_LATITUDE);
			ehcacheService.remove(key);
			return null;
		}
		ehcacheService.put(key, positionLatitude);
		return positionLatitude;
	}

	@Override
	public Position getPrePosition(String imei) {
		String prePosStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD+imei, RedisConstant.REDIS_TER_LAST_POS);
		if(StringUtil.isBlank(prePosStr)) {
			return null;
		}
		Position pos = JSONObject.parseObject(prePosStr, Position.class);
		try {
			Long longTime = Long.parseLong(pos.getPointDt());
			pos.setPointDt(DateTimeUtil.getUTCTime(longTime));
			//新网关-->旧网关-->新网关，避免异常
			pos.setLongTime(longTime);
			pos.setExDataMap(PositionUtil.exDataString2Map(pos.getExData()));
		} catch (Exception e) {
			return null;
		}
		return pos;
	}
	
	@Override
	public void modifyLatestPosition(Position position) {
		PositionLatitude positionLatitude = new PositionLatitude();
		positionLatitude.setImei(position.getImei());
		positionLatitude.setLat(position.getLat());
		positionLatitude.setLon(position.getLon());
		positionLatitude.setLongTime(position.getLongTime());
		setCellorWifi(positionLatitude,position);
		ehcacheService.put(RedisConstant.TERMINAL_IMEI_HEAD_LATITUDE+positionLatitude.getImei()+EhcacheConstant.EHCACHE_SHARP+RedisConstant.REDIS_TER_LAST_POS, positionLatitude);
		redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+positionLatitude.getImei(), RedisConstant.TERMINAL_IMEI_HEAD_LATITUDE, JSONObject.toJSONString(positionLatitude));
	}
	@Override
	public void setCellorWifi(PositionLatitude positionLatitude, Position position) {
		if (position.getCalculateType() == null){
			positionLatitude.setCalculateType(LocationEumDef.POINT_TYPE_GPS);
			return;
		}
		positionLatitude.setCalculateType(position.getCalculateType());
		if (position.getCalculateType().equals(LocationEumDef.POINT_TYPE_CELL) && position.getLbsInfo() != null){
			LbsInfo lbsInfo = new LbsInfo();
			lbsInfo.setCellId(position.getLbsInfo().getCellId());
			lbsInfo.setMcc(position.getLbsInfo().getMcc());
			lbsInfo.setMnc(position.getLbsInfo().getMnc());
			lbsInfo.setLac(position.getLbsInfo().getLac());
			positionLatitude.setLbsInfo(lbsInfo);
		}
		if (position.getCalculateType().equals(LocationEumDef.POINT_TYPE_WIFI) && position.getWifiInfoList() != null){
			positionLatitude.setWifiInfoList(position.getWifiInfoList());
		}
	}


}
