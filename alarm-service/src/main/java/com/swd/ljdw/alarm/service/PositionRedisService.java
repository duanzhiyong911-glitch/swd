package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

public interface PositionRedisService {

	PositionDto getPrePosition(String imei);

	PositionDto getBluetoothPrePosition(String imei, String mac);

	void modifyLatestPosition(PositionDto position);

	void modifyBluetoothLatestPosition(PositionDto position, String mac, String bizType);

	void addHistoryPosition(PositionDto position);

	void modifyPunchInPosChangeStatus(PositionDto position,String status);

	String getPunchInPosChangeStatus(PositionDto position);

	boolean hitPushTwImeiList(PositionDto position);

	void modifyPosChargingStatus(PositionDto position, String status);

	String getPosChargingStatus(PositionDto position);
}
