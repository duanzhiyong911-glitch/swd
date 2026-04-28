package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.service.OpenSourceService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 监听并处理推送到指定第三方平台的
 * @author LiuYadai 2023年1月12日11:00:55
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_SOURCE_ALARM, consumerGroup = RocketMQConstant.GROUP_OPEN_SOURCE_ALARM)
public class QueueListenerOpenSourceAlarm implements RocketMQListener<String> {

    @Autowired
    private OpenSourceService openSourceService;

    @Override
    public void onMessage(String alarmMsg) {
        log.debug("open_source_alarm_queue接收到消息:{}", alarmMsg);
        if (StringUtils.isBlank(alarmMsg)) {
            return;
        }
        MachineAlarm machineAlarm = JSON.parseObject(alarmMsg, MachineAlarm.class);
        openSourceService.pushAlarmToSpecifyPlatform(machineAlarm);
    }

}
