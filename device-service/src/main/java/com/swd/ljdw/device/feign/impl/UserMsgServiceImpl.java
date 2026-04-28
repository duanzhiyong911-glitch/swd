package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.alarm.RemoteUserMsgService;
import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;
import com.swd.ljdw.device.feign.UserMsgService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("userMsgService")  
public class UserMsgServiceImpl implements UserMsgService {

	@Autowired
	private RemoteUserMsgService remoteUserMsgService;

	@Override
	public void addUserMsg(AddUserMsgDto addUserMsgDto) {
		remoteUserMsgService.addUserMsg(addUserMsgDto);
	}

}  