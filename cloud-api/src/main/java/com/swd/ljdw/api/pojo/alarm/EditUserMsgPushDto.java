package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Data
public class EditUserMsgPushDto {
    private UserDto user;
    private UserMsgPushRuleDto userMsgPushRule;
    private List<UserCarAlarmSwitchDto> userCarAlarmSwitchList;
}
