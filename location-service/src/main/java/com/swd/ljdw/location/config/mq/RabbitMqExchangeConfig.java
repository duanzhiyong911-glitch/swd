//package com.swd.ljdw.location.config.mq;
//
//import org.springframework.amqp.core.TopicExchange;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @author LSY
// * @since 2023/8/24
// */
//@Configuration
//public class RabbitMqExchangeConfig {
//
//    @Bean(MQConstant.POSITION_ARCHIVE_OVERVIEW_EXCHANGE_BEAN)
//    public TopicExchange swdLjdwPoisitionArchiveOverviewExchange() {
//        return new TopicExchange(MQConstant.POSITION_ARCHIVE_OVERVIEW_EXCHANGE_NAME, false, false);
//    }
//
//    @Bean(MQConstant.LOCATION_OUT_POSTITION_EXCHANGE_BEAN)
//    public TopicExchange locationOutPositionExchange() {
//        return new TopicExchange(MQConstant.LOCATION_OUT_POSTITION_EXCHANGE_NAME, false, false);
//    }
//}
