package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.CarRenewOriginDto;
import com.swd.ljdw.device.entity.po.CarRenew;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 车辆续费
 * @author: saiuna
 * @Date: 2020/11/12  15:05
 */
@Mapper
public interface CarRenewDao {

	void insert(CarRenew carRenew);

	Integer insertBatch(@Param("list") List<CarRenewOriginDto> carRenews);

	List<CarRenew> getRenewMsgByUuid(Map<String, Object> params);

	/**
	 * 获取用户续费记录
	 * @param params 筛选参数
	 * @return List<CarRenew>
	 */
	List<CarRenew> getByUserId(Map<String, Object> params);

	/**
	 * 获取用户续费记录总数
	 * @author: saiuna
	 * @Date: 2020/11/12  11:20
	 */
	Integer getByUserIdCount(Map<String, Object> params);

	/**
	 * 通过UUID查询获取用户续费记录数
	 */
	Integer getRenewMsgCount(Map<String, Object> params);

	/**
	 * 获取续费记录的未读数量
	 * @author: saiuna
	 * @Date: 2020/11/12  11:42
	 */
	Integer getRenewUnReadCount(Map<String, Object> params);

	/**
	 * 获取最新的一条未读记录
	 * @author: saiuna
	 * @Date: 2020/11/18  14:12
	 */
	CarRenew getTopOneUnRead(Map<String, Object> params);

	/**
	 * 获取最新的记录 根据readFlag = 0 未读 1： 已读
	 * @author: saiuna
	 * @Date: 2020/11/18  14:12
	 */
	CarRenew getLastByMap(Map<String, Object> params);

	/**
	 * 获取续费记录总数
	 * @author: saiuna
	 * @Date: 2020/11/19  9:44
	 */
	Integer getRenewCount(Map<String, Object> params);

	/**
	 * 将该用户下的未读续费记录设置为已读
	 * @author: saiuna
	 * @Date: 2020/11/12  11:47
	 */
    void updateRenewRead(Map<String, Object> map);
}