package com.swd.ljdw.general.rocketmq;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.general.entity.pojo.RemoteLbsWifiParseLog;
import com.swd.ljdw.general.service.RemoteLbsWifiParseLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = RocketMQConstant.TOPIC_ADDRESS_PARSE, consumerGroup = RocketMQConstant.GROUP_ADDRESS_PARSE)
public class QueueListenAddressParseLogs implements RocketMQListener<String> {

    @Autowired
    private RemoteLbsWifiParseLogService remoteLbsWifiParseLogService;

    @Override
    public void onMessage(String message) {
        try {
            log.info("第三方地址解析--收到消息=" + message);
            RemoteLbsWifiParseLog remoteLbsWifiParseLog = JSON.parseObject(message, RemoteLbsWifiParseLog.class);
            remoteLbsWifiParseLogService.save(remoteLbsWifiParseLog);
        } catch (Exception e) {
            log.error("第三方地址解析MQ消费异常，消息内容：" + message, e);
        }
    }

}
