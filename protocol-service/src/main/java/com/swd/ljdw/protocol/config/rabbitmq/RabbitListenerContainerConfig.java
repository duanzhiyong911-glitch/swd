package com.swd.ljdw.protocol.config.rabbitmq;

import com.swd.ljdw.protocol.rabbitmq.QueueListenerTerminal;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

/**
 * @author zcone
 */
@Configuration
class RabbitListenerContainerConfig {

    @Bean
    public SimpleMessageListenerContainer downOrderListenerContainer(
            @Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory,
            @Qualifier(RabbitQueueConfig.DOWN_ORDER_QUEUE) Queue queue,
            @Qualifier(QueueListenerTerminal.BEAN_NAME) MessageListener messageListener,
            @Value("${spring.rabbitmq.listener.down-order.concurrency}") Integer concurrency,
            @Value("${spring.rabbitmq.listener.down-order.max-concurrency}") Integer maxConcurrency,
            @Value("${spring.rabbitmq.listener.down-order.prefetch}") Integer prefetch,
            @Value("${spring.rabbitmq.listener.down-order.acknowledge-mode}") AcknowledgeMode acknowledgeMode
    ) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
        container.setQueues(queue);
        container.setMessageListener(messageListener);
        container.setConcurrentConsumers(concurrency);
        container.setMaxConcurrentConsumers(maxConcurrency);
        container.setPrefetchCount(prefetch);
        container.setAcknowledgeMode(acknowledgeMode);
        container.setExposeListenerChannel(true);
        container.setTaskExecutor(new SimpleAsyncTaskExecutor(QueueListenerTerminal.BEAN_NAME));
        return container;
    }

}
