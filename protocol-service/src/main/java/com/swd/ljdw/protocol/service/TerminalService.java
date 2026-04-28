package com.swd.ljdw.protocol.service;

import com.swd.ljdw.protocol.pojo.Terminal;

public interface TerminalService {

	Boolean isTerminalExist(String imei);

	Terminal getTypeByImei(String imei);

	void updatePacketTimeAndActiveTime(String imei);

	void updateOnline(String imei);

//	void updateDelayOfflineTime(String imei);

	void updateCmdSendQueue(String imei);

	String getCmdQueueByImei(String imei);

	void sendOfflineCmd(String imei);

	void delSessionForDelayOffline(String imei);

	void updateProtocalName(String imei, String protoName);

	String getProtocalName(String imei);

	void disconnectByImei(String imei);

	void gatewayTransferMsgProcess(String imei, String cmdQueue);

	void delOfflineCmdCacheByImei(String imei);

	void updateWorkMode(String imei, String workMode);

	String getWorkMode(String imei);

	/**
	 * 获取设备远程关机状态
	 * @param imei
	 * @return
	 */
	String getTerRemoteOfflineStatus(String imei);

	void updateTerRemoteOfflineStatus(String imei, String status);

	void delOnlineCacheByImei(String imei);

	String getConsumeSwitchSignal(String imei);

	void updateTerVin(String imei, String vin);

    Integer getPlatformFlag(String imei);

	void setImeiByFileName(String fileName, String imei);

	Integer getPlatformFlagByFileName(String fileName);

	/**
	 * 更新设备卫星模组id
	 * @param imei
	 * @param satelliteId
	 */
	void updateTerSatelliteId(String imei, String satelliteId,String satelliteIdView);

}
