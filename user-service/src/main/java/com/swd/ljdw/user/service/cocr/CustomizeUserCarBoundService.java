package com.swd.ljdw.user.service.cocr;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBound;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundDTO;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundVO;

import java.util.List;

/**
 * CustomizeUserCarBoundService : 定制用户设备绑定表 服务接口
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
public interface CustomizeUserCarBoundService extends IService<CustomizeUserCarBound> {


	/**
	 * 根据carId查询
	 *
	 * @param carId carId
	 * @return CustomizeUserCarBoundVO 对象
	 */
	List<CustomizeUserCarBoundVO> selectListById(Long carId);

	/**
	 * 根据userId查询
	 *
	 * @param userId
	 * @return CustomizeUserCarBoundVO 对象
	 */
	List<CustomizeUserCarBoundVO> selectListByUserId(Long userId);

	/**
	 * 根据userId和carId查询
	 *
	 * @param userId
	 * @param carId
	 * @return CustomizeUserCarBoundVO 对象
	 */
	CustomizeUserCarBoundVO selectByUserIdAndCarId(Long userId, Long carId);

	/**
	 * 根据条件查询
	 *
	 * @param customizeUserCarBound 对象
	 * @return CustomizeUserCarBound
	 */
	CustomizeUserCarBound selectOne(CustomizeUserCarBound customizeUserCarBound);

	/**
	 * 插入记录
	 *
	 * @param customizeUserCarBound 对象
	 * @return int
	 */
	int insert(CustomizeUserCarBound customizeUserCarBound);

	/**
	 * 修改记录
	 *
	 * @param customizeUserCarBound 对象
	 * @return int
	 */
	int update(CustomizeUserCarBound customizeUserCarBound);

	/**
	 * 批量插入
	 *
	 * @param carBoundDTO 对象列表
	 */
	CarDto insertBatch(CustomizeUserCarBoundDTO carBoundDTO);

	/**
	 * 批量插入-PC
	 *
	 * @param carBoundDTO 对象列表
	 */
	JsonResult<List<String>> insertBatchPc(CustomizeUserCarBoundDTO carBoundDTO);

	int deleteBatchIds(List<String> list, Long carId);
}
