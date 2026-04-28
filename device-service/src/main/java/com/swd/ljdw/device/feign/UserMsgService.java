package com.swd.ljdw.device.feign;

import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;

/**
 * @author zcone
 */
public interface UserMsgService {

    void addUserMsg(AddUserMsgDto addUserMsgDto);

}
