package com.swd.ljdw.user.rabbitmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.EmailChannelConstant;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.user.constant.translate.EmailTranslation;
import com.swd.ljdw.user.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
		selectorExpression = RocketMQConstant.TAG_EMAIL_PUSH_CAPTCHA_COMMON,
		consumerGroup = RocketMQConstant.GROUP_EMAIL_PUSH_CAPTCHA_COMMON
)
public class QueueListenerEmailPushCommonCaptcha implements RocketMQListener<MessageExt> {

	@Autowired
	private RedisService redisService;

	@Autowired
	private MQProducer mQProducer;

	@Value("${spring.profiles.active}")
	private String env;
    @Autowired
    private LanguageTransService languageTransService;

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
			log.info("consumerGroup[{}]收到推送消息={}", RocketMQConstant.GROUP_EMAIL_PUSH_CAPTCHA_COMMON, respMsg);
			JSONObject object = JSON.parseObject(respMsg);
			EmailUser emailUser = JSONObject.parseObject(object.getString("data"), EmailUser.class);
			handleEmailCaptcha(emailUser);
			log.info("发送邮箱验证码：{}", emailUser.toString());
		} catch (Exception e) {
			log.error("consumerGroup[{}]消费异常，消息内容：{}，异常信息：{}", RocketMQConstant.GROUP_EMAIL_PUSH_CAPTCHA_COMMON, respMsg, e);
		}
	}

	public void handleEmailCaptcha(EmailUser emailUser) {
		if (emailUser == null) {
			return;
		}
		//String title = getVlaueConfiguration("Email verification code", emailUser.getLang());
		//String context1 = getVlaueConfiguration("Dear user, the platform verification code is", emailUser.getLang());
		//String context2 = getVlaueConfiguration("which is valid for 30 minutes. If it is not your own operation, please ignore it", emailUser.getLang());
		//String context = context1 + " " + emailUser.getCode() + " ," + context2;
		Map<Integer, String> translateMap = languageTransService.translate(EmailTranslation.TRANS_TYPE.getType(), EmailTranslation.TRANS_CODE_LIST, emailUser.getLang());
		String titleTran = translateMap.get(EmailTranslation.TITLE.getTransCode());
		String contextTran = translateMap.get(EmailTranslation.CONTEXT.getTransCode());
		String title = StringUtil.isNotBlank(titleTran) ? titleTran : "Email verification code";
		String context = StringUtil.isNotBlank(contextTran) ? contextTran : "Dear user, the platform verification code is %s,which is valid for 30 minutes. If it is not your own operation, please ignore it";
		context = String.format(context, emailUser.getCode());

		EmailPushDto emailPushDto = new EmailPushDto(title, context, emailUser.getEmail(), EmailChannelConstant.BUSINESS);
		mQProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
	}

	private String getVlaueConfiguration(String alarm, String lang) {
		Object alarmType = null;
		String JSON = redisService.get(RedisConstant.LANG_TRANS, alarm);
		if (JSON == null) {
			// todo 翻译
//			Tlanguagetrans tlanguagetrans = tlanguagetransDao.findTlanguagetrans(alarm);
//			if (lang.equals("id")) {
//				alarmType = getFieldValueByName("yn", tlanguagetrans);
//			} else {
//				alarmType = getFieldValueByName(lang, tlanguagetrans);
//			}
		} else {
			JSONObject jsonObject = JSONObject.parseObject(JSON);
			if (lang.equals("id")) {
				alarmType = jsonObject.getString("yn");
			} else {
				String defaultLang;
				if ("internal".equals(env)) {
					defaultLang = "cn";
				} else {
					defaultLang = "en";
				}
				lang =  LangConstant.getLanCode(lang, defaultLang);
				alarmType = jsonObject.getString(lang);
			}

		}

		return String.valueOf(alarmType);
	}

}