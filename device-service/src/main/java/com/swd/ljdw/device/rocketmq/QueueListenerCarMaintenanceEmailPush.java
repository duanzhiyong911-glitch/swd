package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.constant.CarBussinessConstant;
import com.swd.ljdw.device.constant.UserMsgConstant;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenanceMsg;
import com.swd.ljdw.device.entity.pojo.PushRule;
import com.swd.ljdw.device.feign.PushRuleService;
import com.swd.ljdw.device.service.CarMaintenanceService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author zcone
 */
//@Slf4j
//@Component
//@RocketMQMessageListener(
//		topic = RocketMQConstant.TOPIC_EMAIL_PUSH_CAR_MAINTENANCE,
//		consumerGroup = RocketMQConstant.GROUP_EMAIL_PUSH_CAR_MAINTENANCE
//)
//public class QueueListenerCarMaintenanceEmailPush implements RocketMQListener<String> {
//
//	@Autowired
//	private PushRuleService pushRuleService;
//
//	@Autowired
//	private CarMaintenanceService carMaintenanceService;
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
//			log.info("consumerGroup[{}]收到推送消息={}", RocketMQConstant.GROUP_EMAIL_PUSH_CAR_MAINTENANCE, respMsg);
//			JSONObject object = JSON.parseObject(respMsg);
//			List<CarMaintenanceMsg> maintenanceMsgs = JSONArray.parseArray(object.getString("data"), CarMaintenanceMsg.class);
//			carMaintenanceService.handlePushCarMaintenanceEmail(maintenanceMsgs);
//			log.info("处理里程保养邮件消息数量：{}", maintenanceMsgs.size());
//		} catch (Exception e) {
//			log.error("consumerGroup[{}]消费异常，消息内容：{}", RocketMQConstant.GROUP_EMAIL_PUSH_CAR_MAINTENANCE, respMsg, e);
//		}
//	}
//
//	private void handlePushCarMaintenanceEmail(List<CarMaintenanceMsg> maintenanceMsgs) {
//		if (CollectionUtils.isEmpty(maintenanceMsgs)) {
//			return;
//		}
//
//		Map<String, PushRule> ruleMap = new HashMap<>();
//		for (CarMaintenanceMsg maintenance : maintenanceMsgs) {
//			Long fkId = maintenance.getFkId();
//			Integer fkIdType = maintenance.getFkIdType();
//			String ruleKey = fkId + "_" + fkIdType;
//			PushRule pushRule;
//			if (ruleMap.containsKey(Objects.toString(fkId))) {
//				pushRule = ruleMap.get(ruleKey);
//			} else {
//				pushRule = pushRuleService.getByPushType(fkId, fkIdType, UserMsgDigestKindConstant.MAINTENANCE);
//				if (pushRule == null) {
//					log.warn("fkId: {}, fkIdType: {}, 车俩名称 为 {}， 未设置邮箱或已禁用邮箱推送", fkId, fkIdType, maintenance.getMachineName());
//					continue;
//				}
//				ruleMap.put(ruleKey, pushRule);
//			}
//
//			String recipients = pushRule.getEmail();
//			//推送收件人
//			if (StringUtil.isBlank(recipients)) {
//				log.warn("fkId:{}, fkIdType: {}, 未设置收件人，不进行邮件推送", fkId, fkIdType);
//				continue;
//			}
//
//			Integer state = maintenance.getState();
//			String context = UserMsgConstant.getCarMaintenaceMsg(state, pushRule.getLang());
//			String title = "[" + maintenance.getMachineName() + "] " + UserMsgConstant.getMaintenaceTitle(state, pushRule.getLang());
//
//			context = context.replace("[device]", maintenance.getMachineName());
//			if (state == CarBussinessConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode()) {
//				context = context.replace("[mileages]", maintenance.getNextMileage() + "");
//			} else {
//				context = context.replace("[mileages]", maintenance.getMileages() / 1000 + "");
//			}
//
//			if (state == CarBussinessConstant.MileageMaintenanceEnum.PRE_3_DAY.getCode() ||
//					state == CarBussinessConstant.MileageMaintenanceEnum.TIME_UP.getCode()) {
//				context = context.replace("[nextTime]", maintenance.getNextTime());
//			}
//
//			EmailPushDto emailPushDto = new EmailPushDto(title, context, recipients, EmailChannelConstant.COMMON);
//			mQProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
//		}
//	}
//
//}