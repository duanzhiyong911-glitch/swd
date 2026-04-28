package com.swd.ljdw.function.pack.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.activity.Label;

import java.util.List;

/**
 * ILabelService :  服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface ILabelService extends IService<Label>{


	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return Label 对象
	 */
	Label selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param label 对象
	 * @return Label
	 */
	Label selectOne(Label label);

	/**
	 * 插入记录
	 *
	 * @param label 对象
	 * @return int
	 */
	int insert(Label label);

	/**
	 * 修改记录
	 *
	 * @param label 对象
	 * @return int
	 */
	int update(Label label);

	/**
	 * 批量插入
	 *
	 * @param labelList 对象列表
	 *
	 */
	void insertBatch(List<Label> labelList);

	/**
	 * 批量更新
	 *
	 * @param labelList 对象列表
	 *
	 */
	void updateBatch(List<Label> labelList);

}
