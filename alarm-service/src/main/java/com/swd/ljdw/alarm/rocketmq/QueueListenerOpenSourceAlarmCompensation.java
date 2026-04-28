package com.swd.ljdw.alarm.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.constant.OpenSourceAlarmCompensation;
import com.swd.ljdw.alarm.entity.dto.mq.MqMsgOpenSourceAlarmDto;
import com.swd.ljdw.alarm.service.OpenSourceService;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 延迟队列的普通队列监听消费
 * @author LiuYadai 2023年1月16日11:45:48
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_OPEN_SOURCE_ALARM_COMPENSATION, consumerGroup = RocketMQConstant.GROUP_OPEN_SOURCE_ALARM_COMPENSATION)
public class QueueListenerOpenSourceAlarmCompensation implements RocketMQListener<String> {

    @Autowired
    private OpenSourceService openSourceService;

    @Override
    public void onMessage(String reimburseMsg) {
        log.info("接收到第三方告警补偿消息:{}", reimburseMsg);
        if (StringUtils.isBlank(reimburseMsg)) {
            return;
        }
        MqMsgOpenSourceAlarmDto mqMsg = JSON.parseObject(reimburseMsg, MqMsgOpenSourceAlarmDto.class);
        OpenSourceAlarmCompensation routingKey = mqMsg.getRoutingKey();
        if (OpenSourceAlarmCompensation.WITHDRAW_1MIN.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_5MIN, 2);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_5MIN.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_10MIN, 3);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_10MIN.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_30MIN, 4);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_30MIN.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_1H, 5);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_1H.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_3H, 6);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_3H.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_6H, 7);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_6H.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, OpenSourceAlarmCompensation.WITHDRAW_12H, 8);
        } else if (OpenSourceAlarmCompensation.WITHDRAW_12H.equals(routingKey)) {
            openSourceService.pushAlarmMsgByHttp(mqMsg, null, 9);
        } else {
            log.error("接收到的第三方告警补偿消息未指定路由键");
        }
    }

}
