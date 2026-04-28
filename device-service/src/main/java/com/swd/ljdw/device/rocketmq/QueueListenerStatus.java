package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.TerminalStatus;
import com.swd.ljdw.device.service.PositionService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_GATEWAY_STATUS,
		consumerGroup = RocketMQConstant.GROUP_GATEWAY_STATUS,
		consumeMode = ConsumeMode.ORDERLY
)
public class QueueListenerStatus implements RocketMQListener<MessageExt> {
	@Autowired
	private PositionService positionService;

	@Override
	public void onMessage(MessageExt messageExt) {
		String respMsg = Optional.ofNullable(messageExt)
				.map(MessageExt::getBody)
				.map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
				.orElse("");
		try {
			if (StringUtil.isBlank(respMsg)) {
				return;
			}
			MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
			int msgId = mqMsg.getMsgId();
			if (MqMsgIdConstant.QUEUE_STATUS_ID == msgId) {
				log.info("收到网关状态数据ICCID={}", respMsg);
				TerminalStatus terStatus = JSONObject.parseObject(mqMsg.getData().toString(), TerminalStatus.class);
				positionService.iccidHandle(terStatus);
			}
		} catch (Exception e) {
			log.error("数据{}，MQ消费异常{}", respMsg, e);
		}
	}
	
}
