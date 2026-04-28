package com.swd.ljdw.alarm.mapper.core;



import com.swd.ljdw.alarm.entity.po.OpenSourcePushRecord;

import java.util.List;

/**
 * 开放资源推送记录dao
 * @author LiuYadai 2023年1月13日14:04:34
 */
public interface OpenSourcePushRecordMapper {

	/**
	 * 新增数据
	 *
	 * @param openSourcePushRecord 实例对象
	 * @return 影响行数
	 */
	int insert(OpenSourcePushRecord openSourcePushRecord);
	/**
	 * 批量新增数据
	 *
	 * @param entities List<OpenSourcePushRecord> 实例对象列表
	 * @return 影响行数
	 */
	int insertBatch(List<OpenSourcePushRecord> entities);

	/**
	 * 更新数据
	 *
	 * @param openSourcePushRecord 实例对象
	 * @return 影响行数
	 */
	int update(OpenSourcePushRecord openSourcePushRecord);

}