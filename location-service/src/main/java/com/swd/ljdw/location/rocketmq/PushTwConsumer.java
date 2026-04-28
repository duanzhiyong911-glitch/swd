package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.constant.PosPushConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.service.PositionPushService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author admin
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_PUSH_TW,
		selectorExpression = "*",
		consumerGroup = RocketMQConstant.CONSUMER_GROUP_TW)
public class PushTwConsumer implements RocketMQListener<String> {

	@Autowired
	private PositionPushService positionPushService;

	@Override
	public void onMessage(String respMsg) {
		log.info("ter_tw_push收到消息={}", respMsg);
		try {
			JSONObject object = JSON.parseObject(respMsg);
			int msgId = object.getIntValue("msgId");
			Position position = object.getObject("data", Position.class);

			if (MqConstant.MSG_ID_ACC_ON == msgId) {
				//点火
				positionPushService.positionPushHandler(position, PosPushConstant.PUSH_TYPE_ACC_ON);
			} else if (MqConstant.MSG_ID_ACC_OFF == msgId) {
				//熄火
				positionPushService.positionPushHandler(position, PosPushConstant.PUSH_TYPE_ACC_OFF);
			} else if (MqConstant.MSG_ID_POSITION == msgId) {
				//GPS定位
				positionPushService.positionPushHandler(position, PosPushConstant.PUSH_TYPE_POS);
			} else {
				log.warn("未知消息ID，消息内容：" + respMsg);
			}
		} catch (Exception e) {
			log.error("ter_tw_push队列MQ消费异常，消息内容：" + respMsg, e);
		}
	}
}
