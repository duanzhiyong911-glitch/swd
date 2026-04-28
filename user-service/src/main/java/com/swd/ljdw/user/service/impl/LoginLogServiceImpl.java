package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.LoginLogMsg;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.service.LoginLogService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.JacksonUtils;
import com.swd.ljdw.user.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service("loginLogService")
public class LoginLogServiceImpl implements LoginLogService {

	@Autowired
	private MQProducer mqProducer;

	@Override
	public void insert(LoginLogMsg loginLog) {
		if(StringUtil.isBlank(loginLog.getLoginTime())){
			loginLog.setLoginTime(DateTimeUtil.getUTCNowTime());
		}
		mqProducer.sendLogQueue(RocketMQConstant.TOPIC_LOGIN_LOG, JacksonUtils.getBeanToJson(loginLog));
	}

}

