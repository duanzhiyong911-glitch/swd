package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.alarm.RemoteUserMsgPushRuleService;
import com.swd.ljdw.api.pojo.alarm.EditUserMsgPushDto;
import com.swd.ljdw.api.pojo.alarm.UserDto;
import com.swd.ljdw.api.pojo.alarm.UserIdDto;
import com.swd.ljdw.user.convertor.UserMsgPushRuleConvertor;
import com.swd.ljdw.user.entity.dto.mid.UserCarAlarmSwitchDto;
import com.swd.ljdw.user.entity.dto.mid.UserMsgPushRuleDto;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.UserMsgPushRuleService;
import com.swd.ljdw.user.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service("userMsgPushRuleService")
public class UserMsgPushRuleServiceImpl implements UserMsgPushRuleService {

    @Autowired
    private RemoteUserMsgPushRuleService remoteUserMsgPushRuleService;

    @Override
    public void editMsgPush(User subAlarmUser, UserMsgPushRuleDto pushRule, List<UserCarAlarmSwitchDto> pushSwitches) {
        EditUserMsgPushDto dto = new EditUserMsgPushDto();
        dto.setUser(BeanUtil.copyToEntity(subAlarmUser, UserDto.class));
        dto.setUserMsgPushRule(UserMsgPushRuleConvertor.INSTANCE.dtoToRemoteDto(pushRule));
        dto.setUserCarAlarmSwitchList(UserMsgPushRuleConvertor.INSTANCE.userCarAlarmSwitchDtoToRemoteDto(pushSwitches));
        remoteUserMsgPushRuleService.editMsgPush(dto);
    }

    @Override
    public void addDefaultMsgPush(User user) {
        remoteUserMsgPushRuleService.addDefaultMsgPush(BeanUtil.copyToEntity(user, UserDto.class));
    }
    @Override
    public void deleteMsgPush(long userId) {
        UserIdDto dto = new UserIdDto();
        dto.setUserId(userId);
        remoteUserMsgPushRuleService.deleteMsgPush(dto);
    }

}
