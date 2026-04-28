package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.UserCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.UserMsgPushRule;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;

import java.util.List;

public interface UserMsgPushRuleService {

	void insert(UserMsgPushRule pushRule);
	
	void updateByFkId(UserMsgPushRule pushRule);

	void editByUserId(UserMsgPushRule pushRule);

	void editMsgPush(TokenUser user, Boolean subAlarm, UserMsgPushRule pushRule, List<UserCarAlarmSwitch> pushSwitches);

	void addDefaultMsgPush(UserVo user);

	void deleteMsgPush(long fkId);

	void editMsgPushEnt(User subAlarmUser, UserMsgPushRule pushRuleView, List<UserCarAlarmSwitch> pushSwitches);

    UserMsgPushRule getByFkId(Long fkId, Integer fkIdType);

	List<UserMsgPushRule> getByEmployeeFkIds(List<Long> fkIds);
}
