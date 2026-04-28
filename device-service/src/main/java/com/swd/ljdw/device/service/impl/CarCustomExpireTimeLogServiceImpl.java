package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.entity.po.CarCustomExpireTimeLog;
import com.swd.ljdw.device.mapper.core.CarCustomExpireTimeLogDao;
import com.swd.ljdw.device.service.CarCustomExpireTimeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service("carServiceTimeLogService")
public class CarCustomExpireTimeLogServiceImpl implements CarCustomExpireTimeLogService {

	@Autowired
	private CarCustomExpireTimeLogDao carCustomExpireTimeLogDao;

	@Override
	public void insert(CarCustomExpireTimeLog log) {
		carCustomExpireTimeLogDao.insert(log);
	}

	@Override
	public void insertBatch(List<CarCustomExpireTimeLog> logs) {
     	carCustomExpireTimeLogDao.insertBatch(logs);
	}

}
