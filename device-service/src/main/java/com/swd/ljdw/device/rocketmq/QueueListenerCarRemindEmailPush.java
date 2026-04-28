package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.entity.po.CarRemindPushRule;
import com.swd.ljdw.device.service.CarRemindPushRuleService;
import com.swd.ljdw.device.service.mq.MQProducer;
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
 * @author zcone
 */
//@Slf4j
//@Component
//@RocketMQMessageListener(
//		topic = RocketMQConstant.TOPIC_EMAIL_PUSH_CAR_REMIND,
//		consumerGroup = RocketMQConstant.GROUP_EMAIL_PUSH_CAR_REMIND
//)
//public class QueueListenerCarRemindEmailPush implements RocketMQListener<String> {
//
//	@Autowired
//	private CarRemindPushRuleService carRemindPushRuleService;
//
//	@Autowired
//	private MQProducer mQProducer;
//
//	@Override
//	public void onMessage(String respMsg) {
//		try {
//			if (StringUtil.isBlank(respMsg)) {
//				return;
//			}
//			log.info("consumerGroup[{}]收到推送消息={}", RocketMQConstant.GROUP_EMAIL_PUSH_CAR_REMIND, respMsg);
//			JSONObject object = JSON.parseObject(respMsg);
//			List<CarRemindMsg> remindMsgs = JSONArray.parseArray(object.getString("data"), CarRemindMsg.class);
//			carRemindPushRuleService.handlePushRemindEmail(remindMsgs);
//			log.info("处理到期提醒消息数量：{}", remindMsgs.size());
//		} catch (Exception e) {
//			log.error("consumerGroup[{}]消费异常，消息内容：{}", RocketMQConstant.GROUP_EMAIL_PUSH_CAR_REMIND, respMsg, e);
//		}
//	}
//
//	private void handlePushRemindEmail(List<CarRemindMsg> carRemindMsgs) {
//		for (CarRemindMsg remindMsg : carRemindMsgs) {
//			CarRemindPushRule pushRule = carRemindPushRuleService.getByCarId(remindMsg.getCarId());
//			if (pushRule == null || StringUtil.isBlank(pushRule.getEmailAddress())) {
//				log.warn("carId:" + remindMsg.getCarId() + "未设置收件人，不进行邮件推送");
//				continue;
//			}
//			String subject = remindMsg.getMachineName() + ":" + remindMsg.getItemName();
//			String time;
//			if (StringUtil.isNotBlank(remindMsg.getRemindTimeLocal())) {
//				time = remindMsg.getRemindTimeLocal().substring(0, 19);
//			} else {
//				time = remindMsg.getRemindTime().substring(0, 19) + "(GMT)";
//			}
//
//			String context = time + " " + remindMsg.getMachineName() + " " + remindMsg.getItemName() + " "
//					+ remindMsg.getRemark();
//
//			EmailPushDto emailPushDto = new EmailPushDto(subject, context, pushRule.getEmailAddress(), EmailChannelConstant.COMMON);
//			mQProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
//		}
//	}
//
//}