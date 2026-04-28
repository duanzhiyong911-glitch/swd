//package com.swd.ljdw.location.config.mq;
//
//import org.springframework.amqp.core.AmqpTemplate;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.amqp.rabbit.core.RabbitTemplate;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @Description rabbitmq模板
// * @Author ZCone
// * @Since 2023/3/16 18:17
// */
//@Configuration
//public class RabbitMqTemplateConfig {
//
//    @Bean(name = MQConstant.POSITION_ARCHIVE_OVERVIEW_TEMPLATE_BEAN)
//    public AmqpTemplate amqpPoisitonArchive(
//            @Qualifier(MQConstant.DEFAULT_CONNECTION_FACTORY_NAME) ConnectionFactory connectionFactory
//    ) {
//        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
//        rabbitTemplate.setExchange(MQConstant.POSITION_ARCHIVE_OVERVIEW_EXCHANGE_NAME);
//        return rabbitTemplate;
//    }
//
//    @Bean(name = MQConstant.LOCATION_OUT_POSTITION_TEMPLATE_BEAN)
//    public AmqpTemplate locationOutPosition(
//            @Qualifier(MQConstant.LOCATION_OUT_CONNECTION_FACTORY_NAME) ConnectionFactory connectionFactory
//    ) {
//        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
//        rabbitTemplate.setExchange(MQConstant.LOCATION_OUT_POSTITION_EXCHANGE_NAME);
//        return rabbitTemplate;
//    }
//}
