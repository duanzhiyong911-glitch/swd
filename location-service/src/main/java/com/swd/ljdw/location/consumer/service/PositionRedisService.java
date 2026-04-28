package com.swd.ljdw.location.consumer.service;

import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;

import java.util.List;

public interface PositionRedisService {

	GwPosition getPrePosition(String imei);

	void modifyLatestPosition(GwPosition position);

	void addHistoryPosition(GwPosition position);

	<T> List<T> getAndDelHisCache(String cacheKey, String batchKey, Class<T> clazz);

	void modifyPunchInPosChangeStatus(GwPosition position,String status);

	String getPunchInPosChangeStatus(GwPosition position);

	boolean hitPushTwImeiList(GwPosition position);

	void modifyPosChargingStatus(GwPosition position, String status);

	String getPosChargingStatus(GwPosition position);
}
