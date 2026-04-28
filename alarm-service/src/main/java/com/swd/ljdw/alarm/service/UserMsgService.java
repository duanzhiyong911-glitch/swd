package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.po.UserMsg;
import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;

import java.util.List;
import java.util.Map;

/**
 * 用户消息service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserMsgService {
	
	/**
	 * 添加
	 * @param userMsg
	 */
	void insert(UserMsg userMsg);
	
	/**
	 * 更新为已经读
	 * @param alarmId
	 */
	void updateRead(String alarmId);
	
	/**
	 * 更新用户所有消息为已经读
	 * @param fkIdType
	 * @param fkId
	 */
	void updateAllRead(Integer fkIdType,Long fkId);
	
	
	/**
	 * 分页查询总数
	 * @param fkIdType
	 * @param fkId
	 * @param mapType
	 * @param focus
	 * @param alarmTypes
	 * @return
	 */
	Integer getNotReadByUserPageCount(Integer fkIdType,Long fkId,Integer msgType);
	
	/**
	 * 分页查询数据
	 * @param fkIdType
	 * @param fkId
	 * @param mapType
	 * @param focus
	 * @param alarmTypes
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<UserMsg> getNotReadByUserPage(Integer fkIdType,Long fkId,Integer msgType,Integer rowCount, Integer pageNO);
	
	
	/**
	 * 删除旧消息
	 * @param fkIdType
	 * @param fkId
	 * @param msgType
	 */
	void delOldMsg(Integer fkIdType,Long fkId,Long carId,Integer msgType);
	
	/**
	 * 获取最新一条消息
	 * @param fkIdType
	 * @param fkId
	 * @param msgType
	 * @return
	 */
	UserMsg getNew(Integer fkIdType,Long fkId,Integer msgType);

	UserMsg getUserCarMsg(Integer fkIdType, Long fkId, Long carId, Integer msgType);


	/**
	 * 获取一条未读信息
	 * @author: saiuna
	 * @Date: 2020/10/28  15:05
	 */
	UserMsg getTop1UnRead(Map<String, Object> map);

	void addUserMsg(AddUserMsgDto addUserMsgDto);

	UserMsg getTop1UnReadByParam(Integer fkIdType, Long fkId, Integer msgType);
}