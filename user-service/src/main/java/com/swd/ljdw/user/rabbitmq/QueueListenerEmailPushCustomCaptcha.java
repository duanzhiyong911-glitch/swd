package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.constant.translate.EmailTranslation;
import com.swd.ljdw.user.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(
		topic = RocketMQConstant.TOPIC_EMAIL_PUSH_CAPTCHA,
		selectorExpression = RocketMQConstant.TAG_EMAIL_PUSH_CAPTCHA_ELHALCON,
		consumerGroup = RocketMQConstant.GROUP_EMAIL_PUSH_CAPTCHA_ELHALCON
)
public class QueueListenerEmailPushCustomCaptcha implements RocketMQListener<MessageExt> {
	@Autowired
	private LanguageTransService languageTransService;

	@Autowired
	private MQProducer mQProducer;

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
			log.info("consumerGroup[{}]收到推送消息={}", RocketMQConstant.GROUP_EMAIL_PUSH_CAPTCHA_ELHALCON, respMsg);
			EmailUser emailUser = JSONObject.parseObject(respMsg, EmailUser.class);
			handleElhalconEmailCaptcha(emailUser);
			log.info("发送elhalcon邮箱验证码：{}", emailUser.toString());
		} catch (Exception e) {
			log.error("consumerGroup[{}]消费异常，消息内容：{}，异常信息：", RocketMQConstant.GROUP_EMAIL_PUSH_CAPTCHA_ELHALCON, respMsg, e);
		}
	}

	private void handleElhalconEmailCaptcha(EmailUser emailUser) {
		if (emailUser == null) {
			return;
		}
		Map<Integer, String> translateMap = languageTransService.translate(EmailTranslation.TRANS_TYPE.getType(), EmailTranslation.TRANS_CODE_LIST, emailUser.getLang());
		String titleTran = translateMap.get(EmailTranslation.TITLE.getTransCode());
		String contextTran = translateMap.get(EmailTranslation.CONTEXT.getTransCode());
		String title = StringUtil.isNotBlank(titleTran) ? titleTran : "Email verification code";
		String context = StringUtil.isNotBlank(contextTran) ? contextTran : "Dear user, the platform verification code is %s,which is valid for 30 minutes. If it is not your own operation, please ignore it";
		context = String.format(context, emailUser.getCode());

		EmailPushDto emailPushDto = new EmailPushDto(title, context, emailUser.getEmail(), EmailChannelConstant.ELHALCON);
		mQProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
	}

}