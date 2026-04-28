package com.swd.ljdw.alarm.mapper.core;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SystemSettingMapper {

	/**
	 * 根据配置类型查询配置值
	 * @param configType	配置类型
	 * @return	配置值
	 */
	String queryConfigValueByConfigType(@Param("configType") String configType);
	
}
