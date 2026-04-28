package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.dto.CarRenewOriginDto;
import com.swd.ljdw.device.entity.po.CarRenew;
import com.swd.ljdw.device.entity.pojo.business.CarRenewDto;
import com.swd.ljdw.device.service.CarRenewService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * 异步处理续费记录
 * @author: saiuna
 * @Date: 2020/12/2  16:20
 */
@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_CAR_RENEW,
		consumerGroup = RocketMQConstant.GROUP_CAR_RENEW
)
public class QueueListenerCarRenew implements RocketMQListener<MessageExt> {

	@Autowired
	private CarRenewService carRenewService;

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
			log.info("异步处理 续费记录={}", respMsg);
			
			/**判断消息类型*/
			JSONObject object=JSON.parseObject(respMsg);
			int msgId=object.getIntValue("msgId");
			if(msgId == MqMsgIdConstant.MQ_MSG_ID_RECORD_NOTICE){
				log.info("开始处理续费通知/记录, content={}", respMsg);
				List<CarRenew> renews = JSONArray.parseArray(object.getString("data"), CarRenew.class);
				carRenewService.handleBatch(BeanUtil.copyToList(renews, CarRenewOriginDto.class));
			}

			if(msgId == MqMsgIdConstant.MQ_MSG_ID_RECORD_NOTICE_BATCH){
				log.info("开始处理操作者续费通知/记录, content={}", respMsg);
				CarRenewDto carRenewDto = JSONObject.parseObject(object.getString("data"), CarRenewDto.class);
				carRenewService.handleBatch(carRenewDto);
			}
			
		} catch (Exception e) {
			log.error("续费记录 MQ消费异常", e);
		}
	}
	
}
