package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarRemindMsg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * @author admin
 */
@Mapper
public interface CarRemindMsgDao {
	
	Integer insert(CarRemindMsg carRemindMsg);
	
	Integer insertBatch(@Param("list") List<CarRemindMsg> carRemindMsgs);
	
	Integer getRemindMsgPageCount(Map<String,Object> params);
	/**
	 * 分页查询到期提醒消息
	 * @param params 筛选参数
	 * @return List<CarRemindMsg>
	 */
	List<CarRemindMsg> getRemindMsgPage(Map<String,Object> params);

	Integer updateReadByIdsBatch(Map<String,Object> params);

	Integer updateAllReadByUser(Map<String,Object> params);

	Integer deleteByIdsBatch(Map<String,Object> params);

	Integer deleteAllByUser(Map<String,Object> params);

	CarRemindMsg selectCarRemindByMsg(String detailId);

}
