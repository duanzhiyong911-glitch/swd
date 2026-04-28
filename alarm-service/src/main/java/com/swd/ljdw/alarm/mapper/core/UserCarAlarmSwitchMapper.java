package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 车辆平台告警开关dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface UserCarAlarmSwitchMapper {
	
	/**
	 * 加载所有开关
	 */
	List<UserCarAlarmSwitch> getAll();
	
	/**
	 * 添加
	 * @param userCarAlarmSwitch
	 */
	void insert(UserCarAlarmSwitch userCarAlarmSwitch);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	List<UserCarAlarmSwitch> getByUser(Map<String,Object> params);

	/**
	 * 根据用户id查询事件中心配置
	 */
	List<UserCarAlarmSwitch> getVideoByUser(Map<String,Object> params);
	
	/**
	 * 根据用户id和类型查询
	 * @param params
	 * @return
	 */
	UserCarAlarmSwitch getByFkIdAndType(Map<String,Object> params);
	
	/**
	 * 更新
	 * @param userCarAlarmSwitch
	 */
	void update(@Param("userCarAlarmSwitch") UserCarAlarmSwitch userCarAlarmSwitch);
	
	/**增加邮件推送和汽车金融推送开关*/
	void insertPushSwitch(UserCarAlarmSwitch userCarAlarmSwitch);
	
	/**增加邮件推送和汽车金融推送开关*/
	void updatePushSwitch(UserCarAlarmSwitch userCarAlarmSwitch);
	void deleteByUserId(@Param("fkId") long fkId);

    List<UserCarAlarmSwitch> getByEntIdList(Map<String, Object> params);

    UserCarAlarmSwitch getByEntId(Map<String, Object> params);

	void insertPushSwitchEnt(UserCarAlarmSwitch pushSwitch);

	void updatePushSwitchEnt(UserCarAlarmSwitch pushSwitch);

	void updateEventCenterToastConfig(@Param("entities") List<UserCarAlarmSwitch> entities);

	void insertOrUpdateBatch(@Param("entities") List<UserCarAlarmSwitch> entities);

	void updateIsPcOpenAndIsOpenByFkIds(@Param("fkIds") List<Long> fkIds);

	List<UserCarAlarmSwitch> pageByStartId(@Param("startId") Long startId, @Param("pageSize") int pageSize);
}