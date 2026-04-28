package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.mid.UserCarAlarmSwitchDto;
import com.swd.ljdw.user.entity.dto.mid.UserMsgPushRuleDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface UserMsgPushRuleConvertor {

    UserMsgPushRuleConvertor INSTANCE = Mappers.getMapper(UserMsgPushRuleConvertor.class);

    com.swd.ljdw.api.pojo.alarm.UserMsgPushRuleDto dtoToRemoteDto(UserMsgPushRuleDto dto);

    List<com.swd.ljdw.api.pojo.alarm.UserCarAlarmSwitchDto> userCarAlarmSwitchDtoToRemoteDto(List<UserCarAlarmSwitchDto> userCarAlarmSwitchDtoList);

}
