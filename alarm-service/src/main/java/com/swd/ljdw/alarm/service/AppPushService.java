package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mid.UserMsgPush;
import com.swd.ljdw.alarm.entity.po.AppPush;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;

import java.util.List;

/**
 * App推送service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface AppPushService {

	/**
	 * 添加
	 * @param appPush
	 */
	void replaceInto(AppPush appPush);

	/**
	 *  根据clientId查询
	 * @param clientId
	 * @return
	 */
	AppPush getByClientId(String clientId);

	/**
	 * 更新
	 * @param appPush
	 */
	void update(AppPush appPush);
	/**
	 * 删除
	 * @param clientId
	 * @param fkId
	 * @param fkIdType
	 */
	void del(String clientId, Long fkId, Integer fkIdType);

	void delCache(String clientId, Long fkId, Integer fkIdType);

    void del(String clientId);

    AppPush getByTypeAndId(Integer type, Long id);

	void handlePush(List<CarAlarm> carAlarms);

    void handlePushOrderResponse(UserMsgPush userMsg);
	/**
	 * 通过id和type删除
	 * @param id
	 * @param type
	 */
	void delByIdAndType(Long id, Integer type);

	List<AppPush> getBatchByStartId(Long id);

    List<AppPush> getByFkIdDtos(List<RemoteFkIdResDto> fkIdDtos);

	void delByIdAndTypeAndClientId (String clientId, Integer fkIdType, Long fkId);
}