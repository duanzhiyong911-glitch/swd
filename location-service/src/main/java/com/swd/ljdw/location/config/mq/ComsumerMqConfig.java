//package com.swd.ljdw.location.config.mq;
//
//import com.swd.ljdw.location.consumer.service.QueueListenerPosition;
//import org.springframework.amqp.core.AcknowledgeMode;
//import org.springframework.amqp.core.MessageListener;
//import org.springframework.amqp.core.Queue;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.core.task.SimpleAsyncTaskExecutor;
//
//public class ComsumerMqConfig {
//    @Autowired
//    private MqConfig mqConfig;
//
//    public static final String GATEWAY_POSITION_QUEUE_NAME = "gateway_position";
//
//    public static final String GATEWAY_POSITION_QUEUE = "gatewayPositionQueue";
//
//    @Bean(GATEWAY_POSITION_QUEUE)
//    public Queue gatewayPositionQueue() {
//        return new Queue(getConsistentHashingQueueName(GATEWAY_POSITION_QUEUE_NAME), true, false, false);
//    }
//
//    private String getConsistentHashingQueueName(String queueName) {
//        return queueName + MQConstant.DOT + mqConfig.getVer() + MQConstant.DOT + mqConfig.getNodeId();
//    }
//
//    @Bean
//    public SimpleMessageListenerContainer gatewayPositionListenerContainer(
//            @Qualifier(MQConstant.POSITION_CONNECTION_FACTORY_NAME) ConnectionFactory connectionFactory,
//            @Qualifier(MQConstant.GATEWAY_POSITION_QUEUE_BEAN) Queue queue,
//            @Qualifier(QueueListenerPosition.BEAN_NAME) MessageListener messageListener,
//            @Value("${spring.rabbitmq.listener.gateway-position.concurrency}") Integer concurrency,
//            @Value("${spring.rabbitmq.listener.gateway-position.max-concurrency}") Integer maxConcurrency,
//            @Value("${spring.rabbitmq.listener.gateway-position.prefetch}") Integer prefetch,
//            @Value("${spring.rabbitmq.listener.gateway-position.acknowledge-mode}") AcknowledgeMode acknowledgeMode
//    ) {
//        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
//        container.setQueues(queue);
//        container.setMessageListener(messageListener);
//        container.setConcurrentConsumers(concurrency);
//        container.setMaxConcurrentConsumers(maxConcurrency);
//        container.setPrefetchCount(prefetch);
//        container.setAcknowledgeMode(acknowledgeMode);
//        container.setExposeListenerChannel(true);
//        container.setTaskExecutor(new SimpleAsyncTaskExecutor(QueueListenerPosition.BEAN_NAME));
//        return container;
//    }
//}
