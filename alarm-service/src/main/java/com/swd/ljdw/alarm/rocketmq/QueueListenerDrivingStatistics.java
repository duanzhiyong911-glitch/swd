package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.alarm.entity.dto.mq.DrivingStatisticsMsgDto;
import com.swd.ljdw.alarm.service.MachineAlarmService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/11/2
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_STATISTICS_ID, consumerGroup = RocketMQConstant.GROUP_ALARM_STATISTICS)
public class QueueListenerDrivingStatistics implements RocketMQListener<String> {
    @Autowired
    private MachineAlarmService machineAlarmService;

    @Override
    public void onMessage(String message) {
        log.info("收到驾驶统计消息={}", message);
        JSONObject object = JSON.parseObject(message);
        DrivingStatisticsMsgDto drivingStatisticsMsgDto = JSONObject.parseObject(object.getString("data"), DrivingStatisticsMsgDto.class);
        machineAlarmService.drivingStatistics(drivingStatisticsMsgDto);
    }
}
