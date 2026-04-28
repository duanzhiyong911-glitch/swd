package com.swd.ljdw.user.service.cocr;

import com.swd.ljdw.api.pojo.alarm.CarFenceStaDto;

import java.util.List;
/**
 * 电子围栏车辆绑定service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarFenceBoundService {  
	/**
	 * 根据车辆电子围栏id分组查询
	 * @param params
	 * @return
	 */
	List<CarFenceStaDto> groupByCarFenceId(List<Long> carFenceIds);
	

}