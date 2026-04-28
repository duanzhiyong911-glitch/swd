package com.swd.ljdw.general.rocketmq;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.convertor.LoginLogConvertor;
import com.swd.ljdw.commons.pojo.LoginLogMsg;
import com.swd.ljdw.general.service.LoginLogService;
import com.swd.ljdw.general.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 异步处理续费记录
 * @author: saiuna
 * @Date: 2020/12/2  16:20
 */
@Component
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_LOGIN_LOG, consumerGroup = RocketMQConstant.GROUP_LOGIN_LOG)
public class QueueListenerLoginLog implements RocketMQListener<String> {
	@Autowired
	private LoginLogService loginLogService;

	public void onMessage(String respMsg) {
		try {
			log.info("保存登录日志 {}", respMsg);
			LoginLogMsg dto = JacksonUtils.getJsonToBean(respMsg, LoginLogMsg.class);
			loginLogService.insert(LoginLogConvertor.INSTANCE.fromDto(dto));
		} catch (Exception ex) {
			log.error("保存登录日志失败", ex);
		}
	}
	
}
