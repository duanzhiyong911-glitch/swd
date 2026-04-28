package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.pojo.MqMsg;
import com.swd.ljdw.user.entity.pojo.Scanner;
import com.swd.ljdw.user.service.ScanerService;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_GATEWAY_SCANNER,
		consumerGroup = RocketMQConstant.GROUP_GATEWAY_SCANNER
)
public class QueueListenerScanner implements RocketMQListener<MessageExt> {

	@Autowired
	private ScanerService scanerService;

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
			MqMsg mqMsg = JSON.parseObject(respMsg, MqMsg.class);
			int msgId = mqMsg.getMsgId();
			if (MqMsgIdConstant.QUEUE_SCANNER_ID == msgId) {
				log.info("收到网关扫描枪数据={}", respMsg);
				Scanner scanner = JSONObject.parseObject(mqMsg.getData().toString(),Scanner.class);
				scanerService.scanerHandle(scanner);
			}
		} catch (Exception e) {
			log.error("数据{}，MQ消费异常{}", respMsg,e);
		}
	}

}
