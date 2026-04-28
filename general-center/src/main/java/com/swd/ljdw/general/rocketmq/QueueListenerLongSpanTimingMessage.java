package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.model.MqMsg;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.LongSpanTimingMessageMsg;
import com.swd.ljdw.general.constant.LongSpanTimingMessageConstant;
import com.swd.ljdw.general.convertor.LongSpanTimingMessageConvertor;
import com.swd.ljdw.general.service.LongSpanTimingMessageService;
import com.swd.ljdw.general.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/7/31
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_LONG_SPAN_TIMING_MESSAGE,
                            consumerGroup = RocketMQConstant.GROUP_LONG_SPAN_TIMING_MESSAGE)
public class QueueListenerLongSpanTimingMessage implements RocketMQListener<MqMsg<LongSpanTimingMessageMsg>> {
    @Autowired
    private LongSpanTimingMessageService longSpanTimingMessageMsgService;
    @Autowired
    private MQProducer mqProducer;

    /** 定时扫描间隔的2倍 */
    private static final Duration SEND_DIRECTLY = Duration.of(-(LongSpanTimingMessageConstant.SCAN_INTERVAL_MIN * 2), ChronoUnit.MINUTES);

    @Override
    public void onMessage(MqMsg<LongSpanTimingMessageMsg> message) {
        log.info("{} 接收到消息 {}", this.getClass().getSimpleName(), JSON.toJSONString(message));
        if (Objects.isNull(message)||
                Objects.isNull(message.getData())
                || Objects.isNull(message.getTopic())
                || Objects.isNull(message.getData().getMessageBody())
                || Objects.isNull(message.getData().getDeliverTime())) {
            return;
        }
        LongSpanTimingMessageMsg data = message.getData();
        Duration duration = Duration.between(data.getDeliverTime(), LocalDateTime.now(ZoneOffset.UTC));
        if (duration.compareTo(SEND_DIRECTLY) > 0) {
            // 时间差小于定时扫描间隔的2倍直接发送
            mqProducer.sendWithDeliverTimeMs(data.getTopic(), data.getMessageBody(), data.getDeliverTime().toInstant(ZoneOffset.UTC).toEpochMilli());
        } else {
            longSpanTimingMessageMsgService.insert(LongSpanTimingMessageConvertor.INSTANCE.fromMsg(data));
        }
    }
}
