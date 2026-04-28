package com.swd.ljdw.device.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.device.service.dataclean.SpeedDetailsAreArchivedTask;
import com.swd.ljdw.device.service.dataclean.SpeedingDetailsRecordJobHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * @author ch
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = RocketMQConstant.TOPIC_SPEEDING_DETAILS_DATA_CLEAN,
        consumerGroup = RocketMQConstant.GROUP_SPEEDING_DETAILS_DATA_CLEAN,
        consumeThreadNumber = 10
)
public class QueueListenerOverSpeedAlarmDetailsDataClean implements RocketMQListener<MessageExt> {

    private final SpeedingDetailsRecordJobHandler speedingDetailsRecordJobHandler;

    @Override
    public void onMessage(MessageExt messageExt) {
        String respMsg = Optional.ofNullable(messageExt)
                .map(MessageExt::getBody)
                .map(bodyByteArr -> new String(bodyByteArr, StandardCharsets.UTF_8))
                .orElse(StringUtils.EMPTY);
        log.info("[超速报警详单归档任务]数据清洗队列收到消息:{}", respMsg);
        try {
            executeTask(respMsg);
        } catch (Exception e) {
            log.error("speeding_details_data_clean消费异常,消息:{" + respMsg + "}", e);
        }
    }

    private void executeTask(String respMsg) {
        long start = System.currentTimeMillis();
        log.info("[超速报警详单归档任务]数据清洗队任务---开始执行，开始时间：{}", start);
        SpeedDetailsAreArchivedTask speedDetailsAreArchivedTask = JSON.parseObject(respMsg, SpeedDetailsAreArchivedTask.class);
        speedingDetailsRecordJobHandler.doDataCleansing(speedDetailsAreArchivedTask);
        long end = System.currentTimeMillis();
        log.info("[超速报警详单归档任务]数据清洗队任务---执行结束，结束时间：{}，执行耗时：{}", end, (end - start));
    }
}
