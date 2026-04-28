package com.swd.ljdw.general.rocketmq;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.SysLogMsg;
import com.swd.ljdw.general.convertor.SysLogConvertor;
import com.swd.ljdw.general.entity.po.SysLog;
import com.swd.ljdw.general.service.SysLogService;
import com.swd.ljdw.general.service.UserService;
import com.swd.ljdw.general.util.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 保存系统日志
 * @author: saiuna
 * @Date: 2020/12/2  16:20
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_SYS_LOG, consumerGroup = RocketMQConstant.GROUP_SYS_LOG)
public class QueueListenerSysLog implements RocketMQListener<String> {
	@Autowired
	private SysLogService sysLogService;

	@Autowired
	private UserService userService;

	public void onMessage(String respMsg) {
		try {
			log.info("保存系统日志 {}", respMsg);
			SysLogMsg sysLogMsg = JacksonUtils.getJsonToBean(respMsg, SysLogMsg.class);
			if (Objects.isNull(sysLogMsg)) {
				return;
			}
			SysLog sysLog = SysLogConvertor.INSTANCE.fromMsg(sysLogMsg);
			sysLog.setEntName(userService.getEntName(sysLog.getEntId()));
			sysLogService.save(sysLog);
		} catch (Exception ex) {
			log.error("保存系统日志失败", ex);
		}
	}
	
}
