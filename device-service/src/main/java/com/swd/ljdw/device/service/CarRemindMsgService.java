package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.po.CarRemindMsg;
import java.util.List;

public interface CarRemindMsgService {
	
	Integer insert(CarRemindMsg carRemindMsg);
	
	Integer insertBatch(List<CarRemindMsg> carRemindMsgs);
	
	Integer getRemindMsgPageCount(Long fkId, Integer fkIdType, Boolean readFlag);

	/**
	 * 分页查询到期提醒消息
	 * @param fkId 用户id
	 * @param fkIdType 用户类型
	 * @param rowCount 行数
	 * @param pageNO 页码
	 * @param readFlag 已读标志
	 * @return List<CarRemindMsg>
	 */
	List<CarRemindMsg> getRemindMsgPage(Long fkId, Integer fkIdType, Integer rowCount, Integer pageNO, Boolean readFlag);

	Integer updateReadByIdsBatch(List<String> ids, Long userId, Integer userType);

	Integer updateAllReadByUser(Long fkId, Integer fkIdType);

	Integer deleteByIdsBatch(String ids, Long fkId, Integer fkIdType);

	Integer deleteAllByUser(Long fkId, Integer fkIdType, Boolean readFlag);

	void updateReadBatch(String ids, Long fkId, Integer fkIdType);

	void updateReadAll(Long fkId, Integer fkIdType, Integer minorKind);

	void deleteBatch(String ids, Long fkId, Integer fkIdType);

	void deleteAll(Long fkId, Integer fkIdType, Boolean readFlag);

	CarRemindMsg carRemindInfo(String detailId);

}
