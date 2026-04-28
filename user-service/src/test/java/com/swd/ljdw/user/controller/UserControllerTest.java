package com.swd.ljdw.user.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.user.UserApplication;
import com.swd.ljdw.user.entity.pojo.MqMsg;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.rabbitmq.QueueListenerEmailPushCommonCaptcha;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageExt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.UnsupportedEncodingException;

import static cn.hutool.core.util.ObjectUtil.serialize;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest(classes = UserApplication.class)
class UserControllerTest {

    @Autowired
    private UserController userController;
    @Autowired
    private QueueListenerEmailPushCommonCaptcha queueListenerEmailPushCommonCaptcha;

    @Test
    void sendCodeToEm() {

        String uuid = "511707D46903486DBFB9B311C252E5EE";
        String userNameOrImei = "frjxs";

        userController.sendCodeToEm(uuid,userNameOrImei);
    }

    @Test
    void  sendEmail() throws JsonProcessingException, UnsupportedEncodingException {
        EmailUser emailUser= new EmailUser(1815932023580131330L,"frjxs","分润经销商","905283180@qq.com");
        emailUser.setCode("123456");
        emailUser.setLang("en");

        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EMAIL_CAPTCHA);

        mqMsg.setData(emailUser);
        MessageExt messageExt = new MessageExt();
        ObjectMapper objectMapper = new ObjectMapper();
        byte[] body = objectMapper.writeValueAsString(mqMsg).getBytes("UTF-8");
        messageExt.setBody(body);
        queueListenerEmailPushCommonCaptcha.onMessage(messageExt);
    }
}