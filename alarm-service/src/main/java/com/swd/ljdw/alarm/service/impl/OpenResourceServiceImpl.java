package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.service.OpenResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class OpenResourceServiceImpl implements OpenResourceService {
    @Autowired
    private MQProducerImpl mqProducer;

    @Override
    public void pushMachineAlarmMsgToQueue(MachineAlarm machineAlarm) {
        // 消费者去进行进一步的业务处理
        if (Objects.nonNull(machineAlarm)) {
            mqProducer.sendOpenSourceAlarm(JSON.toJSONString(machineAlarm));
        }
    }

}
