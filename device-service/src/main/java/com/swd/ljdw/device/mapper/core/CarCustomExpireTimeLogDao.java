package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarCustomExpireTimeLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface CarCustomExpireTimeLogDao {
	void insert(CarCustomExpireTimeLog log);
	
	void insertBatch(@Param("list") List<CarCustomExpireTimeLog> logs);
	
}