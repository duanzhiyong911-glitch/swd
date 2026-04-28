package com.swd.ljdw.protocol.service;

import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.PositionLatitude;

public interface PositionRedisService {

	PositionLatitude getPrePositionLatitude(String imei);

	Position getPrePosition(String imei);

	void modifyLatestPosition(Position position);

	void setCellorWifi(PositionLatitude positionLatitude, Position position);

}
