package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.dto.mid.UserMsgPushRuleDto;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.dto.mid.UserCarAlarmSwitchDto;

import java.util.List;

/**
 * @author zcone
 */
public interface UserMsgPushRuleService {

    void editMsgPush(User subAlarmUser, UserMsgPushRuleDto pushRule, List<UserCarAlarmSwitchDto> pushSwitches);

    void addDefaultMsgPush(User user);

    void deleteMsgPush(long userId);

}
