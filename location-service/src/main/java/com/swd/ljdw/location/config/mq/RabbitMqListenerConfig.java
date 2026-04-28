//package com.swd.ljdw.location.config.mq;
//
//import com.swd.ljdw.location.service.impl.QueueListenterPositionArchive;
//import org.springframework.amqp.core.AcknowledgeMode;
//import org.springframework.amqp.core.MessageListener;
//import org.springframework.amqp.core.Queue;
//import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
//import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
//import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//
///**
// * @Description rabbitmq监听
// * @Author ZCone
// * @Since 2023/3/16 20:36
// */
//@Configuration
//public class RabbitMqListenerConfig {
//
//
//    /**
//     * 消息监听配置
//     *
//     * @param connectionFactory 连接工厂
//     * @param messageListener   监听实现类
//     * @param concurrency       the concurrency
//     * @param maxConcurrency    the max concurrency
//     * @param prefetch          the prefetch
//     * @param acknowledgeMode   the acknowledge mode
//     * @return the simple message listener container
//     */
//    @Bean("positionArchiveMessageContainer")
//    public SimpleMessageListenerContainer positionArchiveMessageContainer(
//            @Qualifier(MQConstant.DEFAULT_CONNECTION_FACTORY_NAME) ConnectionFactory connectionFactory,
//            @Qualifier(MQConstant.POSITION_ARCHIVE_OVERVIEW_QUEUE_BEAN) Queue queue,
//            @Qualifier(QueueListenterPositionArchive.BEAN_NAME) MessageListener messageListener,
//            @Value("${spring.rabbitmq.listener.simple.concurrency}") Integer concurrency,
//            @Value("${spring.rabbitmq.listener.simple.max-concurrency}") Integer maxConcurrency,
//            @Value("${spring.rabbitmq.listener.simple.prefetch}") Integer prefetch,
//            @Value("${spring.rabbitmq.listener.simple.acknowledge-mode}") AcknowledgeMode acknowledgeMode
//    ) {
//        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
//        //监听的队列
//        container.setQueues(queue);
//        container.setExposeListenerChannel(true);
//        container.setMaxConcurrentConsumers(maxConcurrency);
//        container.setConcurrentConsumers(concurrency);
//        container.setPrefetchCount(prefetch);
//        //自动应答
//        container.setAcknowledgeMode(acknowledgeMode);
//        container.setMessageListener(messageListener);
//        return container;
//    }
//
//}
