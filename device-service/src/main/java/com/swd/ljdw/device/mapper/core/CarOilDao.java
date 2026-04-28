package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarOil;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

/**
 * 油量
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
public interface CarOilDao {
	/**
	 * 添加
	 * @param carOilDto
	 * @return
	 */
	void insert(CarOil carOil);
		
	/**
	 * 根据id查询
	 * @param carId
	 * @return
	 */
	CarOil getByCarId(Long carId);
	/**
	 * 根据设备id和油量排行等级查询
	 * @param params 筛选参数
	 * @return List<CarOilDto>
	 */
	List<CarOil> listCarOils(Map<String,Object> params);
	
	/**
	 * 更新
	 * @param carOilDto
	 */
	void update(CarOil carOil);
	
	/**
	 * 删除
	 * @param carId
	 */
	void del(Long carId);
	
	void deleteCarOil(Map<String,Object> params);
	
}