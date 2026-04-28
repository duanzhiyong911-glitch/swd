package com.swd.ljdw.device.service;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.device.entity.po.CarRemind;
import com.swd.ljdw.device.entity.po.CarRemindPushRule;

import java.util.List;

/**
 * @author admin
 */
public interface CarRemindService {
	/**
	 * 通过CarId查询
	 * @param carId 设备id
	 * @return List<CarRemind>
	 */
	List<CarRemind> listByCarId(Long carId);
	
	CarRemind getById(Long carRemindId);

	Integer updateById(CarRemind carRemind);

	Integer deleteById(Long carRemindId);

	/**
	 * 到期提醒的批量删除
	 * @param carRemindIds 到期提醒id
	 * @return 删除数量
	 */
	Integer deleteByIdsBatch(String carRemindIds);

	Integer editCarRemind(CarRemind carRemind);

	Integer editCarRemindBatch(List<CarRemind> carReminds);
	
	Integer insert(CarRemind carRemind);

	JSONObject listCarRemindByCarId(Long carId);

	void editCarRemindBatch(List<CarRemind> carReminds, CarRemindPushRule carRemindPushRule);

	List<CarRemind> listRemindByDayInterval(Boolean firstFlag, Boolean lastFlag, Integer preDayInterval, Integer dayInterval, Integer offsetMin);

	Integer updateOldRemindTimeById(CarRemind carRemind);

}
