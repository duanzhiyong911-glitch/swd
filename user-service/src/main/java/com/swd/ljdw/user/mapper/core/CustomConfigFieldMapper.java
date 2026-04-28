package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.CustomConfigField;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @description:
 * @author: yanliang
 * @create: 2026-01-15 17:09
 **/
@Mapper
public interface CustomConfigFieldMapper extends BaseMapper<CustomConfigField> {


	/**
	 * 根据展示位置 获取默认字段列表
	 * @param displayList 展示位置列表
	 * @return 默认自定义字段列表
	 */
	List<CustomConfigField> getDefaultFieldConfigByDisplay (@Param("displayList") List<Integer> displayList);
}
