package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.consumer.service.GwPositionService;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.TerminalStatus;
import com.swd.ljdw.location.feign.dto.MqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author admin
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_GATEWAY_POSITION,
		selectorExpression = "*",
		consumerGroup = RocketMQConstant.GROUP_GATEWAY_POSITION,
		consumeThreadNumber = 96,
		consumeMode = ConsumeMode.ORDERLY)
public class PositionConsumer implements RocketMQListener<MessageExt> {

	@Autowired
	private GwPositionService positionService;

	@Override
	public void onMessage(MessageExt messageExt) {
		String respMsg = "";
		try {
			respMsg = new String(messageExt.getBody(), "UTF-8");
			MqMsg mqMsg = JSON.parseObject(respMsg,MqMsg.class);
			int msgId = mqMsg.getMsgId();
			if (MqMsgIdConstant.QUEUE_POSITION_ID == msgId) {
				log.info("PositionConsumer 收到网关定位数据={}", respMsg);
				GwPosition position = JSONObject.parseObject(mqMsg.getData().toString(), GwPosition.class);
				positionService.positionHandle(position);

			}else if (MqMsgIdConstant.QUEUE_STATUS_ID == msgId) {
				log.info("PositionConsumer 收到网关状态数据={}", respMsg);
				TerminalStatus terStatus = JSONObject.parseObject(mqMsg.getData().toString(), TerminalStatus.class);
				positionService.statusHandle(terStatus);

			} else if (MqMsgIdConstant.QUEUE_BATCH_POSITION_MSG_ID == msgId) {
				log.info("PositionConsumer 收到网关批量定位数据={}", respMsg);
				List<GwPosition> positionList = JSONArray.parseArray(mqMsg.getData().toString(), GwPosition.class);
				positionService.batchPositionHandle(positionList);

			}else {
				log.info("QueueListenerPosition 未知ID类型，内容为[{}]", respMsg);
			}
		} catch (Exception e) {
			log.error("QueueListenerPosition 数据{}，MQ消费异常{}", respMsg, e);
		}
	}
}
