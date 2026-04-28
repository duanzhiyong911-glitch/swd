package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_TERMINAL_MSG,
		consumerGroup = RocketMQConstant.GROUP_TERMINAL_MSG
)
public class QueueListenterTerMsg implements RocketMQListener<MessageExt> {

	@Autowired
	private CarService carService;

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
			log.info("QueueListenterTerMsg 收到消息="+respMsg);
			JSONObject object=JSON.parseObject(respMsg);
			int msgId=object.getIntValue("msgId");
			if(MqMsgIdConstant.MQ_MSG_ID_TER_ACTIVE==msgId){
				//新网关使用
				Car car = JSONObject.parseObject(object.getString("data"), Car.class);
				carService.handleMachineActive(car);
				log.info("队列处理激活消息1条");
			}else if(MqMsgIdConstant.MQ_MSG_ID_TER_ONLINE==msgId){
				Car car = JSONObject.parseObject(object.getString("data"), Car.class);
				carService.handleMachineOnline(car);
				log.info("队列处理上线消息1条");
			}else if(MqMsgIdConstant.MQ_MSG_ID_TREE_START==msgId){
//				carService.updateOnline2Tree();
				log.info("树组件重启，初始化统计数据");
			}else if(MqMsgIdConstant.MQ_MSG_ID_TER_OFFLINE==msgId){
				Car car = JSONObject.parseObject(object.getString("data"), Car.class);
				carService.handleMachineOffline(car);
				log.info("队列处理离线线消息1条");
			} else {
				log.warn("QueueListenterTerMsg 未知消息ID，消息内容："+respMsg);
			}
		} catch (Exception e) {
			log.error("ter_msg队列MQ消费异常，消息内容：{}", respMsg,e);
		}
	}

}