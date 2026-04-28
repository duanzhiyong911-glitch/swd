package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.entity.po.CarRemindPushRule;
import com.swd.ljdw.device.mapper.core.CarRemindPushRuleDao;
import com.swd.ljdw.device.service.CarRemindPushRuleService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service("carRemindPushRuleService")
public class CarRemindPushRuleServiceImpl implements CarRemindPushRuleService {

	@Autowired
	private CarRemindPushRuleDao carRemindPushRuleDao;

	@Autowired
	private MQProducer mQProducer;
	
	@Override
	public CarRemindPushRule getByCarId(Long carId) {
		return carRemindPushRuleDao.getByCarId(carId);
	}

	@Override
	public void update(CarRemindPushRule pushRule) {
		carRemindPushRuleDao.update(pushRule);
	}

	@Override
	public void insert(CarRemindPushRule pushRule) {
		carRemindPushRuleDao.insert(pushRule);
	}

	@Override
	@Transactional
	public void edit(CarRemindPushRule pushRule) {
		CarRemindPushRule pushRuleDB = getByCarId(pushRule.getCarId());
		if(pushRuleDB==null) {
			insert(pushRule);
		}else {
			if(pushRule.equals(pushRuleDB)) {
				return;
			}
			update(pushRule);
		}
	}

	@Override
	public void handlePushRemindEmail(List<CarRemindMsg> remindMsgs){
		for (CarRemindMsg remindMsg : remindMsgs) {
			CarRemindPushRule pushRule = this.getByCarId(remindMsg.getCarId());
			if (pushRule == null || StringUtil.isBlank(pushRule.getEmailAddress())) {
				log.warn("carId:" + remindMsg.getCarId() + "未设置收件人，不进行邮件推送");
				continue;
			}
			String subject = remindMsg.getMachineName() + ":" + remindMsg.getItemName();
			String time;
			if (StringUtil.isNotBlank(remindMsg.getRemindTimeLocal())) {
				time = remindMsg.getRemindTimeLocal().substring(0, 19);
			} else {
				time = remindMsg.getRemindTime().substring(0, 19) + "(GMT)";
			}

			String context = time + " " + remindMsg.getMachineName() + " " + remindMsg.getItemName() + " "
					+ remindMsg.getRemark();

			EmailPushDto emailPushDto = new EmailPushDto(subject, context, pushRule.getEmailAddress(), EmailChannelConstant.COMMON);
			mQProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
		}
	}

}
