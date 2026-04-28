package com.swd.ljdw.location.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.service.HellogilLocationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @author admin
 */
@Service
@Slf4j
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_LOCATION,
		selectorExpression = RocketMQConstant.TAG_OPEN_LOCATION_HELLOGIL,
		consumerGroup = RocketMQConstant.GROUP_OPEN_LOCATION_HELLOGIL)
public class HellogilLocationConsumer implements RocketMQListener<String> {

	@Autowired
	private HellogilLocationService hellogilLocationService;

	@Override
	public void onMessage(String posStr) {
		log.info("hellogil_location接收到消息:{}", posStr);
		try {
			if (StringUtils.isBlank(posStr)) {
				return;
			}
			Position position = JSON.parseObject(posStr, Position.class);
			hellogilLocationService.processLocation(position);
		} catch (Exception e) {
			log.error("hellogil_location消费异常,消息:{}", posStr, e);
		}
	}
}
