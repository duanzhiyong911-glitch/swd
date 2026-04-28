//package com.swd.ljdw.pay.config.rabbitMqConfig;
//
//import org.springframework.amqp.core.Binding;
//import org.springframework.amqp.core.DirectExchange;
//import org.springframework.amqp.core.Exchange;
//import org.springframework.amqp.core.Queue;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Configuration
//public class RabbitMqYzhConfigTest {
//
//    @Autowired
//    private RabbitMqYzhConfig rabbitMqYzhConfig;
//
//    @Bean
//    public Exchange declareYzhExchange(){
//        return new DirectExchange(rabbitMqYzhConfig.getExchange(),true,false);
//    }
//
//    @Bean
//    public Queue declareYzhOrdinaryQueue(){
//        return new Queue(rabbitMqYzhConfig.getOrdinaryQueue(),true,false,false);
//    }
//    @Bean
//    public Queue declareYzhFirstDelayQueue(){
//        Map<String,Object> arguments = new HashMap<>();
//        arguments.put("x-dead-letter-exchange", rabbitMqYzhConfig.getExchange());
//        arguments.put("x-dead-letter-routing-key", rabbitMqYzhConfig.getOrdinaryRouteKey());
//        arguments.put("x-message-ttl", rabbitMqYzhConfig.getFirstDelayTime());
//        /**
//         * @param name 队列名字
//         * @param durable 是否持久化
//         * @param exclusive 是否排他
//         * @param autoDelete 是否自动删除
//         * @param arguments 一些参数
//         * */
//        return new Queue(rabbitMqYzhConfig.getFirstDelayQueue(),true,false,false,arguments);
//    }
//
//    @Bean
//    public Queue declareYzhSecondDelayQueue(){
//        Map<String,Object> arguments = new HashMap<>();
//        arguments.put("x-dead-letter-exchange", rabbitMqYzhConfig.getExchange());
//        arguments.put("x-dead-letter-routing-key", rabbitMqYzhConfig.getOrdinaryRouteKey());
//        arguments.put("x-message-ttl", rabbitMqYzhConfig.getSecondDelayTime());
//        /**
//         * @param name 队列名字
//         * @param durable 是否持久化
//         * @param exclusive 是否排他
//         * @param autoDelete 是否自动删除
//         * @param arguments 一些参数
//         * */
//        return new Queue(rabbitMqYzhConfig.getSecondDelayQueue(),true,false,false,arguments);
//    }
//
//
//    @Bean
//    public Binding ordinaryYzhQueueBinding(){
//        return new Binding(rabbitMqYzhConfig.getOrdinaryQueue(), Binding.DestinationType.QUEUE,
//                rabbitMqYzhConfig.getExchange(), rabbitMqYzhConfig.getOrdinaryRouteKey(),null);
//    }
//
//    @Bean
//    public Binding firstDelayYzhQueueBinding() {
//        return new Binding(rabbitMqYzhConfig.getFirstDelayQueue(), Binding.DestinationType.QUEUE,
//                rabbitMqYzhConfig.getExchange(), rabbitMqYzhConfig.getFirstDelayRouteKey(),null);
//    }
//
//    @Bean
//    public Binding secondDelayYzhQueueBinding() {
//        return new Binding(rabbitMqYzhConfig.getSecondDelayQueue(), Binding.DestinationType.QUEUE,
//                rabbitMqYzhConfig.getExchange(), rabbitMqYzhConfig.getSecondDelayRouteKey(),null);
//    }
//}
