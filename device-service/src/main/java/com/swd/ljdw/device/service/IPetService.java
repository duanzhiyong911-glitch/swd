package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.device.entity.po.Pet;

/**
 * IPetService :  服务接口
 *
 * @author : icxx
 * @since 2023-08-23
 * @version 1.0
 */
public interface IPetService extends IService<Pet>{


	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return Pet 对象
	 */
	Pet selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param pet 对象
	 * @return Pet
	 */
	Pet selectOne(Pet pet);

	/**
	 * 根据imei查询
	 *
	 * @param imei imei
	 * @return Pet
	 */
	Pet selectByImei(String imei);

	/**
	 * 插入记录
	 *
	 * @param pet 对象
	 * @return int
	 */
	int insert(Pet pet);

	/**
	 * 修改记录
	 *
	 * @param pet 对象
	 * @return int
	 */
	int update(Pet pet);

}
