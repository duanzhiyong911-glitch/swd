package com.swd.ljdw.location.consumer.service;

import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.TerminalStatus;
import com.swd.ljdw.location.entity.vo.CarInfoVo;

import java.util.List;

public interface GwPositionService {
	void positionHandleProcess(GwPosition position, CarInfoVo carInfoVo);

	void statusHandle(TerminalStatus terStatus);

	void positionHandle(GwPosition position);

//	void iccidHandle(TerminalStatus terStatus);

	void batchPositionHandle(List<GwPosition> positionList);

//	void carInfoHandle(CarInfoMsg carInfoMsg);

	boolean isLbsAndWifiAbroadImeiSet(String imei);
}
