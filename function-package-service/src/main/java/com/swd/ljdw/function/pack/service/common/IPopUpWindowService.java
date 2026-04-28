package com.swd.ljdw.function.pack.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.activity.PopUpWindow;

import java.util.List;

/**
 * IPopUpWindowService :  服务接口
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
public interface IPopUpWindowService extends IService<PopUpWindow>{

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return PopUpWindow 对象
	 */
	PopUpWindow selectById(String id);

	/**
	 * 根据条件查询
	 *
	 * @param popUpWindow 对象
	 * @return PopUpWindow
	 */
	PopUpWindow selectOne(PopUpWindow popUpWindow);

	/**
	 * 批量删除
	 *
	 * @param ids 主键id列表
	 * @return int
	 */
	int deleteBatchIds(List<String> ids);

	/**
	 * 插入记录
	 *
	 * @param popUpWindow 对象
	 * @return int
	 */
	int insert(PopUpWindow popUpWindow);

	/**
	 * 修改记录
	 *
	 * @param popUpWindow 对象
	 * @return int
	 */
	int update(PopUpWindow popUpWindow);

	/**
	 * 批量插入
	 *
	 * @param popUpWindowList 对象列表
	 *
	 */
	void insertBatch(List<PopUpWindow> popUpWindowList);

	/**
	 * 批量更新
	 *
	 * @param popUpWindowList 对象列表
	 *
	 */
	void updateBatch(List<PopUpWindow> popUpWindowList);

	/**
	 * 获取弹窗
	 * @param warmUpFreeWindow
	 * @param activityId
	 * @return
	 */
    PopUpWindow selectWindow(Integer warmUpFreeWindow, Long activityId);
}
