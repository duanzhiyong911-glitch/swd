package com.swd.ljdw.function.pack.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.activity.Button;

import java.util.List;

/**
 * IButtonService :  服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface IButtonService extends IService<Button>{

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return Button 对象
	 */
	Button selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param button 对象
	 * @return Button
	 */
	Button selectOne(Button button);

	/**
	 * 插入记录
	 *
	 * @param button 对象
	 * @return int
	 */
	int insert(Button button);

	/**
	 * 修改记录
	 *
	 * @param button 对象
	 * @return int
	 */
	int update(Button button);

	/**
	 * 批量插入
	 *
	 * @param buttonList 对象列表
	 *
	 */
	void insertBatch(List<Button> buttonList);

	/**
	 * 批量更新
	 *
	 * @param buttonList 对象列表
	 *
	 */
	void updateBatch(List<Button> buttonList);

}
