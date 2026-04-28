package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.service.CarFenceCacheService;
import com.swd.ljdw.alarm.service.CarFenceService;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.CarFenceConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CarFenceCacheServiceImpl implements CarFenceCacheService {

	@Autowired
	private RedisUtils redisUtils;
	@Autowired
	private TerminalCacheService terminalCacheService;
    @Autowired
    private CarFenceService carFenceService;

	@Override
	public List<CarFence> getCarFenceByImei(String imei) {
		String carFenceIds = getCarFenceIdsByImeiFromRedis(imei);
		if(StringUtils.isBlank(carFenceIds)) {
			return null;
		}
		List<Integer> idList = JSON.parseArray(carFenceIds, Integer.class);
		List<CarFence> fenceList = new ArrayList<>(idList.size());
		for(Integer fenceId:idList) {
			CarFence carFence = getCarFenceById(fenceId);
			if(carFence!=null) {
				fenceList.add(carFence);
			}else {
				log.warn("hget ter.{} riskgeo; fenceId={}",imei,fenceId);
			}
		}
		return fenceList;
	}

	private String getCarFenceIdsByImeiFromRedis(String imei) {
		List<Long> carFenceIdList = new LinkedList<>();
		String carFenceIds = redisUtils.hget(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_CAR_FENCE);
		if (StringUtils.isNotBlank(carFenceIds)) {
			carFenceIdList.addAll(JSONObject.parseArray(carFenceIds, Long.class));
		}
		// 汽车金融设备添加汽车金融公有围栏
		if (redisUtils.isMember(RedisConstant.CAR_FINANCE_IMEI_SET, imei)) {
			try (Cursor<String> cursor = redisUtils.sscan(RedisConstant.CAR_FINANCE_PUBLIC_FENCE_SET, RedisConstant.SCAN_1000)) {
				while (cursor.hasNext()) {
					carFenceIdList.add(Long.valueOf(cursor.next()));
				}
			} catch (IOException e) {
                log.error("获取公有围栏失败", e);
            }
        }
		return CollectionUtils.isEmpty(carFenceIdList) ? "" : JSON.toJSONString(carFenceIdList);
	}
	
	private CarFence getCarFenceById(Integer fenceId) {
		String fenceKey = RedisConstant.REDIS_TER_CARFENCE+fenceId;
		CarFence carFence=null;
		try {
			String str = redisUtils.get(fenceKey);
			if(StringUtils.isBlank(str)) {
				CarFence carFenceDb = carFenceService.getById(Long.valueOf(fenceId));
				if (carFenceDb==null){
					log.warn("get riskgeo.{} 异常的围栏数据,fenceId={}", fenceId, fenceId);
					// 缓存5分钟的空值,避免频繁查库
					redisUtils.set(fenceKey, "NULL", 300);
					return null;
				}else {
					redisUtils.set(fenceKey, JSON.toJSONString(carFenceDb));
					carFence=carFenceDb;
				}
			}else {
				if ("NULL".equals(str)) {
					return null;
				} else {
					carFence = JSONObject.parseObject(str, CarFence.class);
				}
			}
		}catch (Exception e) {
			log.error("get riskgeo.{} 围栏数据异常,fenceId={}", fenceId, fenceId, e);
			return null;
		}
		return carFence;
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public List<CarFence> getTeamFenceByImei(String imei) {
		List<Long> parentUserIds = terminalCacheService.getNodeParentList(imei);
		List<CarFence> allFenceList = new ArrayList<>();
		for(Long userId:parentUserIds) {
			String fenceKey = RedisConstant.REDIS_TER_CARFENCE+RedisConstant.REDIS_FENCE_TEAM+userId+"#"+CarFenceConstant.TeamFence;
			
			Map<String,String> map = redisUtils.hmget(fenceKey);
			if(map==null||map.size()==0) {
				continue;
			}
			List<CarFence> fenceList = new ArrayList<>(map.size());
			for(String fenceStr:map.values()) {
				CarFence carFence = JSONObject.parseObject(fenceStr, CarFence.class);
				fenceList.add(carFence);
			}
			allFenceList.addAll(fenceList);
		}
		return allFenceList;
	}
}
