//package com.swd.ljdw.location.config.mq;
//
//import org.springframework.amqp.core.Binding;
//import org.springframework.amqp.core.BindingBuilder;
//import org.springframework.amqp.core.Queue;
//import org.springframework.amqp.core.TopicExchange;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @Description rabbitmq绑定
// * @Author ZCone
// * @Since 2023/3/16 18:35
// */
//@Configuration
//public class RabbitMqBindingConfig {
//
//    @Bean
//    public Binding bindingPositionArchiveOverviewQueue(@Qualifier(MQConstant.POSITION_ARCHIVE_OVERVIEW_QUEUE_BEAN) Queue queue,
//                                                        @Qualifier(MQConstant.POSITION_ARCHIVE_OVERVIEW_EXCHANGE_BEAN) TopicExchange exchange) {
//        return BindingBuilder.bind(queue).to(exchange).with(MQConstant.POSITION_ARCHIVE_OVERVIEW_ROUTINGKEY);
//    }
//
//}
