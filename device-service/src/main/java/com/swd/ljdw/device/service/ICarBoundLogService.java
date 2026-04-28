package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLog;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogDTO;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogInsertDTO;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogReqDTO;

import java.util.List;

/**
 * ICarBoundLogService : 设备绑定日志 服务接口
 *
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
public interface ICarBoundLogService extends IService<CarBoundLog>{


	/**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param tokenUser
     * @param dto       实例类
     * @return page
     */
	PageVO<CarBoundLogDTO> selectPage(TokenUser tokenUser, CarBoundLogReqDTO dto);

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return CarBoundLog 对象
	 */
	CarBoundLog selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param carBoundLog 对象
	 * @return CarBoundLog
	 */
	CarBoundLog selectOne(CarBoundLog carBoundLog);

	/**
	 * 批量删除
	 *
	 * @param imei 设备号
	 * @return int
	 */
	int deleteBatchByImei(String imei);

	/**
	 * 插入记录
	 *
	 * @param insertDTO 对象
	 * @return int
	 */
	int insert(CarBoundLogInsertDTO insertDTO, ToClientUser userToken);

	/**
	 * 修改记录
	 *
	 * @param carBoundLog 对象
	 * @return int
	 */
	int update(CarBoundLog carBoundLog);

	/**
	 * 批量插入
	 *
	 * @param carBoundLogList 对象列表
	 *
	 */
	void insertBatch(List<CarBoundLog> carBoundLogList);

	/**
	 * 批量更新
	 *
	 * @param carBoundLogList 对象列表
	 *
	 */
	void updateBatch(List<CarBoundLog> carBoundLogList);

}
