package com.swd.ljdw.user.mapper.core;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 登录dao
 * @author Leon
 * 2017年2月24日 下午4:02:36
 */
@Mapper
public interface LoginLogDao {

	/**
	 * 用户活跃度 数量  （包含下级，排除车辆用户）
	 * @param date 时间
	 * @return
	 */
	List<Long> findLivelyUserIds(@Param("date") String date);
}