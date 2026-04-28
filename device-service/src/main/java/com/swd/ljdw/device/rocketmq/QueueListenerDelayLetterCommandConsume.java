package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.gateway.TerControl;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.LogUtil;
import com.swd.ljdw.device.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/4/25
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_DELAY_LETTER_COMMAND,
        consumerGroup = RocketMQConstant.GROUP_DELAY_LETTER_COMMAND
)
public class QueueListenerDelayLetterCommandConsume implements RocketMQListener<MessageExt> {

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public void onMessage(MessageExt messageExt) {
        String mqMsgStr = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map((bodyByteArr) -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        LogUtil.info("delay_letter_command_queue接收到消息:{}", mqMsgStr);
        try {
            if (StringUtils.isBlank(mqMsgStr)) {
                return;
            }
            MqMsg<TerControl> mqMsg = JSON.parseObject(mqMsgStr, new TypeReference<MqMsg<TerControl>>(){});
            String imei = Optional.of(mqMsg)
                    .map(MqMsg::getData)
                    .map(TerControl::getImei)
                    .get();
            // todo RocketMQ改造，这里的ter.[imei] gate对应的value值上线时需要修改
            String queueKey = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_GATE_QUEUE);

            mqProducer.sendDataToGatewayMsgQueue(queueKey, mqMsgStr);
        } catch (Exception e) {
            LogUtil.error("delay_letter_command_queue消费异常,消息:{" + mqMsgStr + "}", e);
        }
    }
}
