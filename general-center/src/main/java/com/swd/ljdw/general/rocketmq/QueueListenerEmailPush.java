package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.EmailPushDto;
import com.swd.ljdw.general.util.MailUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_EMAIL_PUSH, consumerGroup = RocketMQConstant.GROUP_EMAIL_PUSH)
public class QueueListenerEmailPush implements RocketMQListener<String> {

    @Autowired
    private MailUtil mailUtil;

    @Override
    public void onMessage(String message) {
        log.info("收到邮箱推送消息={}", message);
        mailUtil.sendMail(JSON.parseObject(message, EmailPushDto.class));
    }

}
