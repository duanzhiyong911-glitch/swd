package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.po.CarCustomExpireTimeLog;
import java.util.List;

public interface CarCustomExpireTimeLogService {
	
	void insert(CarCustomExpireTimeLog log);

	void insertBatch(List<CarCustomExpireTimeLog> logs);
	
}
