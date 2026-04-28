package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.general.config.SnowFlakeComponent;
import com.swd.ljdw.general.entity.pojo.LongSpanTimingMessage;
import com.swd.ljdw.general.mapper.core.LongSpanTimingMessageMapper;
import com.swd.ljdw.general.service.LongSpanTimingMessageService;
import com.swd.ljdw.general.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/7/31
 */
@Slf4j
@Service
public class LongSpanTimingMessageServiceImpl implements LongSpanTimingMessageService {
    @Autowired
    private LongSpanTimingMessageMapper longSpanTimingMessageMapper;
    @Autowired
    private ThreadPoolTaskExecutor longSpanTimingMessageExecutor;
    @Autowired
    private MQProducer mqProducer;

    private static final Integer BATCH_SIZE = 100;

    @Override
    public void insert(LongSpanTimingMessage longSpanTimingMessage) {
        longSpanTimingMessage.setMessageId(SnowFlakeComponent.getInstance().nextId());
        longSpanTimingMessage.setCreateTime(LocalDateTime.now(ZoneOffset.UTC));
        longSpanTimingMessageMapper.insert(longSpanTimingMessage);
    }

    @Override
    public void dispatchBefore(LocalDateTime dateTime) {
        Long lastId = null;
        List<LongSpanTimingMessage> msgList;
        do {
            msgList = longSpanTimingMessageMapper.getBeforeDateTimeAfterId(dateTime, lastId, BATCH_SIZE);
            log.info("从 {} 消息id开始分发 {}(UTC) 之前的定时消息 {} 条", lastId, dateTime, msgList.size());
            for (LongSpanTimingMessage longSpanTimingMessage : msgList) {
                longSpanTimingMessageExecutor.execute(() -> {
                    mqProducer.sendWithDeliverTimeMs(longSpanTimingMessage.getTopic(), longSpanTimingMessage.getMessageBody(),
                            longSpanTimingMessage.getDeliverTime().toInstant(ZoneOffset.UTC).toEpochMilli());
                    this.delete(longSpanTimingMessage.getMessageId());
                });
            }
            LongSpanTimingMessage lastedElement = CollectionUtils.lastElement(msgList);
            if (Objects.nonNull(lastedElement)) {
                lastId = lastedElement.getMessageId();
            }
        } while (!CollectionUtils.isEmpty(msgList));
    }

    @Override
    public void delete(Long messageId) {
        longSpanTimingMessageMapper.deleteById(messageId);
    }
}
