//package com.swd.ljdw.multimedia.config;
//
//import org.springframework.amqp.core.TopicExchange;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @author LSY
// * @since 2023/3/13
// */
//@Configuration
//class RabbitExchangeConfig {
//
//    public static final String VOICE_TOTAL_TIME_EXCHANGE_NAME = "ex_voice_total_time";
//    public static final String UP_ORDER_EXCHANGE_NAME = "up_order";
//    public static final String VOICE_TOTAL_TIME_EXCHANGE = "voiceTotalTimeExchange";
//    public static final String UP_ORDER_EXCHANGE = "upOrderExchange";
//
//    @Bean(VOICE_TOTAL_TIME_EXCHANGE)
//    public TopicExchange voiceTotalTimeExchange() {
//        return new TopicExchange(VOICE_TOTAL_TIME_EXCHANGE_NAME, false, false);
//    }
//
//    @Bean(UP_ORDER_EXCHANGE)
//    public TopicExchange upOrderExchange() {
//        return new TopicExchange(UP_ORDER_EXCHANGE_NAME, false, false);
//    }
//
//}
