package com.swd.ljdw.location.config.mq;

import com.swd.ljdw.commons.constant.RocketMQConstant;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.MessageListenerOrderly;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.protocol.NamespaceUtil;
import org.apache.rocketmq.spring.autoconfigure.RocketMQProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ConsumerRocketMqConfig {

    @Value("${batch-insert-position.pull-batch-size}")
    private int pullBatchSize;

    @Value("${batch-insert-position.pull-threshold-for-queue}")
    private int pullThresholdForQueue;

    @Value("${batch-insert-position.set-pull-interval}")
    private int pullInterval;

    @Value("${batch-insert-position.enable}")
    private boolean enable;

    @Value("${batch-insert-position.consume-thread-max}")
    private int consumeThreadMax;

    @Value("${batch-insert-position.consume-thread-min}")
    private int consumeThreadMin;

//   @Bean
//   public DefaultMQPushConsumer positionMQPushConsumer(RocketMQProperties rocketMQProperties,
//                                                       @Qualifier("batchQueueListenerPositionInsertConsumer") MessageListenerOrderly messageListenerOrderly) throws MQClientException {
//       DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(RocketMQConstant.TOPIC_INSERT_POSITION_GROUP);
//       consumer.setNamesrvAddr(rocketMQProperties.getNameServer());
//       // 设置每次批量消费的消息数量
//       consumer.setConsumeMessageBatchMaxSize(1000);
//
//       if (enable){
//           // 在 ConsumerRocketMqConfig 中添加更多配置
//           consumer.setPullBatchSize(pullBatchSize);  // 增加每次拉取数量
//           consumer.setPullThresholdForQueue(pullThresholdForQueue);  // 增加队列阈值
//           consumer.setPullInterval(pullInterval);  // 设置为立即拉取
//           consumer.setConsumeThreadMax(consumeThreadMax);
//           consumer.setConsumeThreadMin(consumeThreadMin);
//       } else {
//           consumer.setConsumeThreadMax(consumeThreadMax);
//           consumer.setConsumeThreadMin(consumeThreadMin);
//       }
//       consumer.setNamespace(rocketMQProperties.getConsumer().getNamespace());
//       consumer.subscribe(NamespaceUtil.wrapNamespace(consumer.getNamespace(), RocketMQConstant.TOPIC_INSERT_POSITION), "*");
//       consumer.registerMessageListener(messageListenerOrderly);
//       consumer.start();
//       return consumer;
//   }

    @Bean
    public DefaultMQPushConsumer positionLogMQPushConsumer(RocketMQProperties rocketMQProperties,
                                                        @Qualifier("queueListenerPosLogInsertConsumer") MessageListenerOrderly messageListenerOrderly) throws MQClientException {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(RocketMQConstant.TOPIC_POS_LOG_INSERT_GROUP);
        consumer.setNamesrvAddr(rocketMQProperties.getNameServer());
        // 设置每次批量消费的消息数量
        consumer.setConsumeMessageBatchMaxSize(1000);

        if (enable){
            // 在 ConsumerRocketMqConfig 中添加更多配置
            // 增加每次拉取数量
            consumer.setPullBatchSize(pullBatchSize);
            // 增加队列阈值
            consumer.setPullThresholdForQueue(pullThresholdForQueue);
            // 设置为立即拉取
            consumer.setPullInterval(pullInterval);
        }
        consumer.setConsumeThreadMax(consumeThreadMax);
        consumer.setConsumeThreadMin(consumeThreadMin);
        consumer.setNamespace(rocketMQProperties.getConsumer().getNamespace());
        consumer.subscribe(NamespaceUtil.wrapNamespace(consumer.getNamespace(), RocketMQConstant.TOPIC_POS_LOG_INSERT), "*");
        consumer.registerMessageListener(messageListenerOrderly);
        consumer.start();
        return consumer;
    }


//    @Bean
//    public DefaultMQPushConsumer bluetoothPositionMQPushConsumer(RocketMQProperties rocketMQProperties,
//                                                                 @Qualifier("bluetoothPositionBatchInsertConsumer") MessageListenerOrderly messageListenerOrderly)
//            throws MQClientException {
//        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(RocketMQConstant.GROUP_INSERT_POSITION_BLUETOOTH);
//        consumer.setNamesrvAddr(rocketMQProperties.getNameServer());
//        // 设置每次批量消费的消息数量
//        consumer.setConsumeMessageBatchMaxSize(50);
//        consumer.setConsumeThreadMax(4);
//        consumer.setConsumeThreadMin(4);
//        consumer.setNamespace(rocketMQProperties.getConsumer().getNamespace());
//        consumer.subscribe(NamespaceUtil.wrapNamespace(consumer.getNamespace(), RocketMQConstant.TOPIC_INSERT_POSITION_BLUETOOTH), "*");
//        consumer.registerMessageListener(messageListenerOrderly);
//        consumer.start();
//        return consumer;
//    }

}
