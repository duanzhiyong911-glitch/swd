package com.swd.ljdw.protocol.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.constant.MQCache;
import com.swd.ljdw.protocol.constant.PlatformFlag;
import com.swd.ljdw.protocol.constant.RocketConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = RocketConstant.TOPIC_CAR_CHANGE,
		consumerGroup = RocketConstant.GROUP_GATEWAY_CAR_CHANGE,
		messageModel = MessageModel.BROADCASTING)
public class RocketMQListenerCarChange implements RocketMQListener<String> {

	@Autowired
	private TerminalService terminalService;
	
	@Override
	public void onMessage(String respMsg) {
		try {
			PlatformFlagContext.set(PlatformFlag.SAAS);
			MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
			int msgId = mqMsg.getMsgId();
			if(MQCache.MQ_MSGID_CAR_DEL == msgId){
				log.info("收到删除设备消息={}", respMsg);
				Terminal terminal = JSONObject.parseObject(mqMsg.getData().toString(), Terminal.class);
				terminalService.disconnectByImei(terminal.getImei());
			}
		} catch (Exception e) {
			log.error("MQ消费异常", e);
		} finally {
			PlatformFlagContext.reset();
		}
	}
	
}
