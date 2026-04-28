package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.pojo.Position;

public interface PositionRedisService {

	Position getPrePosition(String imei);

}
