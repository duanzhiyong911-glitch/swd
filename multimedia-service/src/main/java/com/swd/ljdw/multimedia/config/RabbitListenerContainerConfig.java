//package com.swd.ljdw.multimedia.config;
//
//import com.swd.ljdw.multimedia.service.mq.QueueListenerFile;
//import com.swd.ljdw.multimedia.service.mq.QueueListenerMultimedia;
//import com.swd.ljdw.multimedia.service.mq.QueueListenerVoice;
//import com.swd.ljdw.multimedia.service.mq.QueueListenerVoiceDownloadTask;
//import org.springframework.amqp.core.AcknowledgeMode;
//import org.springframework.amqp.core.MessageListener;
//import org.springframework.amqp.core.Queue;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.task.SimpleAsyncTaskExecutor;
//
///**
// * @author LSY
// * @since 2023/3/13
// */
//@Configuration
//class RabbitListenerContainerConfig {
//    @Bean
//    public SimpleMessageListenerContainer gatewayVoiceListenerContainer(
//            @Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory,
//            @Qualifier(RabbitQueueConfig.GATEWAY_VOICE_QUEUE) Queue queue,
//            @Qualifier(QueueListenerVoice.BEAN_NAME) MessageListener messageListener,
//            @Value("${spring.rabbitmq.listener.gateway-voice.concurrency}") Integer concurrency,
//            @Value("${spring.rabbitmq.listener.gateway-voice.max-concurrency}") Integer maxConcurrency,
//            @Value("${spring.rabbitmq.listener.gateway-voice.prefetch}") Integer prefetch,
//            @Value("${spring.rabbitmq.listener.gateway-voice.acknowledge-mode}") AcknowledgeMode acknowledgeMode
//    ) {
//        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
//        container.setQueues(queue);
//        container.setMessageListener(messageListener);
//        container.setConcurrentConsumers(concurrency);
//        container.setMaxConcurrentConsumers(maxConcurrency);
//        container.setPrefetchCount(prefetch);
//        container.setAcknowledgeMode(acknowledgeMode);
//        container.setExposeListenerChannel(true);
//        container.setTaskExecutor(new SimpleAsyncTaskExecutor(QueueListenerVoice.BEAN_NAME));
//        return container;
//    }
//
//    @Bean
//    public SimpleMessageListenerContainer gatewayPictureListenerContainer(
//            @Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory,
//            @Qualifier(RabbitQueueConfig.GATEWAY_PICTURE_QUEUE) Queue queue,
//            @Qualifier(QueueListenerMultimedia.BEAN_NAME) MessageListener messageListener,
//            @Value("${spring.rabbitmq.listener.gateway-picture.concurrency}") Integer concurrency,
//            @Value("${spring.rabbitmq.listener.gateway-picture.max-concurrency}") Integer maxConcurrency,
//            @Value("${spring.rabbitmq.listener.gateway-picture.prefetch}") Integer prefetch,
//            @Value("${spring.rabbitmq.listener.gateway-picture.acknowledge-mode}") AcknowledgeMode acknowledgeMode
//    ) {
//        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
//        container.setQueues(queue);
//        container.setMessageListener(messageListener);
//        container.setConcurrentConsumers(concurrency);
//        container.setMaxConcurrentConsumers(maxConcurrency);
//        container.setPrefetchCount(prefetch);
//        container.setAcknowledgeMode(acknowledgeMode);
//        container.setExposeListenerChannel(true);
//        container.setTaskExecutor(new SimpleAsyncTaskExecutor(QueueListenerMultimedia.BEAN_NAME));
//        return container;
//    }
//
//    @Bean
//    @ConditionalOnProperty(name = "spring.rabbitmq.listener.gateway-file.enable", matchIfMissing = true)
//    public SimpleMessageListenerContainer gatewayFileListenerContainer(
//            @Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory,
//            @Qualifier(RabbitQueueConfig.GATEWAY_FILE_QUEUE) Queue queue,
//            @Qualifier(QueueListenerFile.BEAN_NAME) MessageListener messageListener,
//            @Value("${spring.rabbitmq.listener.gateway-file.concurrency}") Integer concurrency,
//            @Value("${spring.rabbitmq.listener.gateway-file.max-concurrency}") Integer maxConcurrency,
//            @Value("${spring.rabbitmq.listener.gateway-file.prefetch}") Integer prefetch,
//            @Value("${spring.rabbitmq.listener.gateway-file.acknowledge-mode}") AcknowledgeMode acknowledgeMode
//    ) {
//        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
//        container.setQueues(queue);
//        container.setMessageListener(messageListener);
//        container.setConcurrentConsumers(concurrency);
//        container.setMaxConcurrentConsumers(maxConcurrency);
//        container.setPrefetchCount(prefetch);
//        container.setAcknowledgeMode(acknowledgeMode);
//        container.setExposeListenerChannel(true);
//        container.setTaskExecutor(new SimpleAsyncTaskExecutor(QueueListenerFile.BEAN_NAME));
//        return container;
//    }
//
//
//    @Bean
//    public SimpleMessageListenerContainer voiceDownloadTaskListenerContainer(
//            @Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory,
//            @Qualifier(RabbitQueueConfig.VOICE_DOWNLOAD_TASK_QUEUE) Queue queue,
//            @Qualifier(QueueListenerVoiceDownloadTask.BEAN_NAME) MessageListener messageListener,
//            @Value("${spring.rabbitmq.listener.voice-download.concurrency}") Integer concurrency,
//            @Value("${spring.rabbitmq.listener.voice-download.max-concurrency}") Integer maxConcurrency,
//            @Value("${spring.rabbitmq.listener.voice-download.prefetch}") Integer prefetch,
//            @Value("${spring.rabbitmq.listener.voice-download.acknowledge-mode}") AcknowledgeMode acknowledgeMode
//    ) {
//        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
//        container.setQueues(queue);
//        container.setMessageListener(messageListener);
//        container.setConcurrentConsumers(concurrency);
//        container.setMaxConcurrentConsumers(maxConcurrency);
//        container.setPrefetchCount(prefetch);
//        container.setAcknowledgeMode(acknowledgeMode);
//        container.setExposeListenerChannel(true);
//        container.setTaskExecutor(new SimpleAsyncTaskExecutor(QueueListenerVoiceDownloadTask.BEAN_NAME));
//        return container;
//    }
//
//}
