package com.swd.ljdw.multmedia.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.multimedia.constant.MQConstant;
import com.swd.ljdw.multimedia.constant.MultimediaConstant;
import com.swd.ljdw.multimedia.constant.RocketMqConstant;
import com.swd.ljdw.multimedia.entity.dto.Multimedia;
import com.swd.ljdw.multimedia.entity.dto.Position;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.remoting.exception.RemotingException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author LSY
 * @since 2023/9/8
 */
@Slf4j
@SpringBootTest
class GateWayAttachTest {


    @Test
    void init() {
        String key = RedisConstant.GATEWAY_PICTURE + "359510084159941" + "." + 1;


    }




    public static void main(String[] args) {
        String key = RedisConstant.GATEWAY_PICTURE + "359510084159941" + "." + 1;
        Multimedia multimedia = new Multimedia();
        multimedia.setImei("359510084159941");
        multimedia.setMultimediaId(1);
        multimedia.setMultimediaFormatEncoding((short) 0);
        multimedia.setMultimediaType(MultimediaConstant.MULTIMEDIA_TYPE_PICTURE);

        Position position = new Position();
        position.setLon(112.22);
        position.setLat(113.5);
        multimedia.setPosition(position);

        MessageExt messageExt = new MessageExt();
        messageExt.setBody(JSONObject.toJSONString(multimedia).getBytes());
        System.out.println(JSONObject.toJSONString(messageExt));

    }
}
