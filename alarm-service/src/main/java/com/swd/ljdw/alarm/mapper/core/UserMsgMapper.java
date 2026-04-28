package com.swd.ljdw.alarm.mapper.core;


import com.swd.ljdw.alarm.entity.po.UserMsg;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户消息dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface UserMsgMapper {
	
	/**
	 * 添加
	 * @param userMsg
	 */
	void insert(@Param("userMsg") UserMsg userMsg);
	
	/**
	 * 更新为已经读
	 * @param msgId
	 */
	void updateRead(@Param("msgId")String msgId);
	
	/**
	 * 更新用户所有消息为已经读
	 * @param params
	 */
	void updateAllRead(Map<String,Object> params);
	
	/**
	 * 分页查询总数
	 * @param params
	 * @return
	 */
	Integer getNotReadByUserPageCount(Map<String,Object> params);
	
	/**
	 * 分页查询数据
	 * @param params
	 * @return
	 */
	List<UserMsg> getNotReadByUserPage(Map<String,Object> params);
	
	/**
	 * 删除老的消息
	 * @param params
	 */
	void delOldMsg(Map<String,Object> params);
	
	UserMsg getUserCarMsg(Map<String,Object> params);
	
	/**
	 * 获取最新一条消息
	 * @param params
	 * @return
	 */
	UserMsg getNew(Map<String,Object> params);

	UserMsg getTop1UnRead(Map<String, Object> map);
}