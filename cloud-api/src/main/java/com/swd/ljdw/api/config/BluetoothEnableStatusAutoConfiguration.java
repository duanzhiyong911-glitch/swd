package com.swd.ljdw.api.config;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.MessageListenerOrderly;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.protocol.NamespaceUtil;
import org.apache.rocketmq.common.protocol.heartbeat.MessageModel;
import org.apache.rocketmq.spring.autoconfigure.RocketMQProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @author lrk
 * @date 2025/11/21
 */
@Configuration
@ComponentScan("com.swd.ljdw.api.rocketmq")
@ConditionalOnProperty(value = BluetoothEnableStatusAutoConfiguration.BLUETOOTH_ENABLE_STATUS, havingValue = "true")
public class BluetoothEnableStatusAutoConfiguration {

    public static final String BLUETOOTH_ENABLE_STATUS = "sync.bluetooth_enable_status";

    @Bean
    public DefaultMQPushConsumer bluetoothEnableStatusMQPushConsumer(RocketMQProperties rocketMQProperties,
                                                                 @Qualifier("bluetoothEnableStatusConsumer") MessageListenerOrderly messageListenerOrderly)
            throws MQClientException {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(RocketMQConstant.GROUP_UPDATE_BLUETOOTH_ENABLE_STATUS);
        consumer.setNamesrvAddr(rocketMQProperties.getNameServer());
        // 设置每次批量消费的消息数量
        consumer.setConsumeMessageBatchMaxSize(1);
        consumer.setConsumeThreadMax(1);
        consumer.setConsumeThreadMin(1);
        consumer.setNamespace(rocketMQProperties.getConsumer().getNamespace());
        consumer.subscribe(NamespaceUtil.wrapNamespace(consumer.getNamespace(), RocketMQConstant.TOPIC_UPDATE_BLUETOOTH_ENABLE_STATUS), "*");
        consumer.registerMessageListener(messageListenerOrderly);
        consumer.setMessageModel(MessageModel.BROADCASTING);
        consumer.start();
        return consumer;
    }

}
