package com.swd.ljdw.user.rabbitmq;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.entity.pojo.Position;
import com.swd.ljdw.user.service.KingmedAssetsLocationService;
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
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_LOCATION,
		selectorExpression = RocketMQConstant.TAG_OPEN_LOCATION_KINGMED,
		consumerGroup = RocketMQConstant.GROUP_OPEN_LOCATION_KINGMED)
public class KingmedAssetsLocationConsumer implements RocketMQListener<String> {

	@Autowired
	private KingmedAssetsLocationService kingmedAssetsLocationService;

	@Override
	public void onMessage(String posStr) {
		log.info("kingmed_assets_location接收到消息:{}", posStr);
		try {
			if (StrUtil.isBlank(posStr)) {
				return;
			}
			Position position = JSON.parseObject(posStr, Position.class);
			kingmedAssetsLocationService.processLocation(position);
		} catch (Exception e) {
			log.error("kingmed_assets_location消费异常,消息:{}", posStr, e);
		}
	}
}
