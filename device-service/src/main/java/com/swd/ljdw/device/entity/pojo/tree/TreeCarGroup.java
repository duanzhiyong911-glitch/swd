package com.swd.ljdw.device.entity.pojo.tree;

import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;

import java.util.List;

/**
 * 车辆分组树
 * @author Leon 
 * 2017年9月12日 下午3:59:44
 */
public class TreeCarGroup {
	/** 车辆 */
	private List<TreeCar> cars;
	/** 分组 */
	private List<CarGroupDto> groups;
	/** 车辆状态 */
	private List<CarStatusDto> carStatus;

	public List<TreeCar> getCars() {
		return cars;
	}

	public void setCars(List<TreeCar> cars) {
		this.cars = cars;
	}

	public List<CarGroupDto> getGroups() {
		return groups;
	}

	public void setGroups(List<CarGroupDto> groups) {
		this.groups = groups;
	}
	

	public List<CarStatusDto> getCarStatus() {
		return carStatus;
	}

	public void setCarStatus(List<CarStatusDto> carStatus) {
		this.carStatus = carStatus;
	}

	@Override
	public String toString() {
		return "TreeCarGroup [cars=" + cars + ", groups=" + groups + ", carStatus=" + carStatus + "]";
	}


}
