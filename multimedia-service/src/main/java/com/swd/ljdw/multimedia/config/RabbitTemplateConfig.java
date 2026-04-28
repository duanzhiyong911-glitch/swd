//package com.swd.ljdw.multimedia.config;
//
//import org.springframework.amqp.core.AmqpTemplate;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @author LSY
// * @since 2023/3/13
// */
//@Configuration
//class RabbitTemplateConfig {
//
//    public static final String AMQP_TEMPLATE_VOICE_TOTAL_TIME = "amqpTemplateVoiceTotalTime";
//    public static final String AMQP_TEMPLATE_UP_ORDER = "amqpTemplateUpOrder";
//
//    @Bean(AMQP_TEMPLATE_VOICE_TOTAL_TIME)
//    public AmqpTemplate amqpTemplateVoiceTotalTime(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
//        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
//        rabbitTemplate.setExchange(RabbitExchangeConfig.VOICE_TOTAL_TIME_EXCHANGE_NAME);
//        return rabbitTemplate;
//    }
//
//    @Bean(AMQP_TEMPLATE_UP_ORDER)
//    public AmqpTemplate amqpTemplateUpOrder(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
//        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
//        rabbitTemplate.setExchange(RabbitExchangeConfig.UP_ORDER_EXCHANGE_NAME);
//        return rabbitTemplate;
//    }
//}
