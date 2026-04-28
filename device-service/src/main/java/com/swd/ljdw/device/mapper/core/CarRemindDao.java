package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarRemind;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface CarRemindDao {
	List<CarRemind> listByCarId(Long carId);
	
	List<Integer> listCarIdsByUser(Long fkId);
	
	CarRemind getById(Long carRemindId);

	Integer updateById(CarRemind carRemind);

	Integer deleteById(Long carRemindId);

	/**
	 * 到期提醒的批量删除
	 * @param params 筛选参数
	 * @return 删除数量
	 */
	Integer deleteByIdsBatch(Map<String,Object> params);
	
	Integer insert(CarRemind carRemind);

	List<CarRemind> listRemindByDayInterval(Map<String,Object> params);

	Integer updateOldRemindTimeById(Map<String,Object> params);
	
}
