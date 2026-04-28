package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

/**
 * 用户车辆告警开关service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserCarAlarmSwitchService {  
	
	
	/**
	 * 添加
	 * @param userCarAlarmSwitch
	 */
	void insert(UserCarAlarmSwitch userCarAlarmSwitch);
	
	/**
	 * 根据用户id查询
	 * @param fkIdType
	 * @param fkId
	 * @return
	 */
	List<UserCarAlarmSwitch> getByUser(Integer fkIdType,Long fkId);

	/**
	 * 根据用户id查询事件中心配置
	 * @param fkIdType
	 * @param fkId
	 * @return
	 */
	List<UserCarAlarmSwitch> getVideoByUser(Integer fkIdType,Long fkId);
	
	/**
	 * 根据用户id和类型查询
	 * @param fkIdType
	 * @param fkId
	 * @param type
	 * @return
	 */
	UserCarAlarmSwitch getByFkIdAndType(Integer fkIdType,Long fkId,Integer type);
	
	/**
	 * 更新
	 * @param userCarAlarmSwitch
	 */
	void update(UserCarAlarmSwitch userCarAlarmSwitch);

	/**
	 * 批量增加或者更新开关
	 * @param userCarAlarmSwitch
	 */
	void addOrUpdate(UserCarAlarmSwitch userCarAlarmSwitch);
	
	/**
	 * 批量增加或者更新开关
	 * @param fkIdType
	 * @param fkId
	 * @param openTypes
	 * @param closeTypes
	 */
	void addOrUpdateBatch(Integer fkIdType,Long fkId,List<Integer> openTypes,List<Integer> closeTypes);

	void editPushSwitchByUserId(List<UserCarAlarmSwitch> pushSwitches);

	List<UserCarAlarmSwitch> getPushSwitchByUser(Integer fkIdType,Long fkId);

    void deleteByUserId(long fkId);

	/**
	 * 合并报警消息类型
	 * @param alarmType 报警类型
	 * @return Integer
	 */
	List<Integer> mergeAlarmTypes(Integer alarmType);

	void updateEventCenterToastConfig(TokenUser user, RemoteEventCenterToastConfigReq configReq);
}