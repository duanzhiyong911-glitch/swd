package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarOilDto;
import com.swd.ljdw.device.entity.dto.req.CarOilBluetoothConfigReq;

import java.util.List;

/**
 * 油量service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarOilService {  
	/**
	 * 添加
	 * @param carOilDto
	 * @return
	 */
	void insert(CarOilDto carOilDto);
		
	/**
	 * 根据id查询
	 * @param carId
	 * @return
	 */
	CarOilDto getByCarId(Long carId);
	
	CarOilDto getCarOilByIdAndGrade(Long carId, Integer oilTankGrade);

	/**
	 * 根据设备id和油量排行等级查询
	 * @param carId 设备id
	 * @param oilTankGrade 油量排行等级
	 * @return List<CarOilDto>
	 */
	List<CarOilDto> listCarOils(Long carId, Integer oilTankGrade);
	
	/**
	 * 更新
	 * @param carOilDto
	 */
	void update(CarOilDto carOilDto);
	
	/**
	 * 删除
	 * @param carId
	 */
	void del(Long carId);
	
	void deleteCarOil(Long carId, Integer oilTankGrade);
	
	/**
	 * 編輯同步
	 *
	 * @param carOilDto     请求参数
	 * @param auxTankSwitch
	 */
	void editSyn(CarOilDto carOilDto, Integer auxTankSwitch);

	/**
	 * 填充设备的蓝牙模块主油箱、副油箱信息
	 *
	 * @param car
	 * @param carOils
	 */
	void fillDeviceBluetoothInfo(CarDto car, List<CarOilDto> carOils);

	void editBluetooth(CarOilBluetoothConfigReq bluetoothConfigReq);
}