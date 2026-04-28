//package com.swd.ljdw.location.config.mq;
//
//import org.springframework.amqp.core.Queue;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @author LSY
// * @since 2023/3/13
// */
//@Configuration
//public class RabbitQueueConfig {
//    @Autowired
//    private MqConfig mqConfig;
//
//    @Bean(MQConstant.POSITION_ARCHIVE_OVERVIEW_QUEUE_BEAN)
//    public Queue positionArchiveOverviewQueue() {
//        return new Queue(MQConstant.POSITION_ARCHIVE_OVERVIEW_QUEUE_NAME, true, false, false);
//    }
//
//
//    @Bean(MQConstant.GATEWAY_POSITION_QUEUE_BEAN)
//    public Queue gatewayPositionQueue() {
//        return new Queue(getConsistentHashingQueueName(MQConstant.GATEWAY_POSITION_QUEUE_NAME), true, false, false);
//    }
//
//    private String getConsistentHashingQueueName(String queueName) {
//        return queueName + MQConstant.DOT + mqConfig.getVer() + MQConstant.DOT + mqConfig.getNodeId();
//    }
//}
