package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.po.CarFence;

import java.util.List;

public interface CarFenceCacheService {

	List<CarFence> getCarFenceByImei(String imei);

	List<CarFence> getTeamFenceByImei(String imei);

}
