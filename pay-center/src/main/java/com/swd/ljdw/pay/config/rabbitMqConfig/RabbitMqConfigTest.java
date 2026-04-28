/*
package com.swd.ljdw.pay.config.rabbitMqConfig;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

*/
/**
 * @ClassName MqDeclareConfigTest
 * @Author wuyz
 * @Date 2022/11/7 15:59
 **//*

@Configuration
public class RabbitMqConfigTest {

    @Autowired
    private RocketMqConfig rocketMqConfig;

    @Bean
    public Exchange declareExchange(){
        return new DirectExchange(rocketMqConfig.getExchange(),true,false);
    }

    @Bean
    public Queue declareOrdinaryQueue(){
        return new Queue(rocketMqConfig.getOrdinaryQueue(),true,false,false);
    }
    @Bean
    public Queue declareFirstDelayQueue(){
        Map<String,Object> arguments = new HashMap<>();
        arguments.put("x-dead-letter-exchange", rocketMqConfig.getExchange());
        arguments.put("x-dead-letter-routing-key", rocketMqConfig.getOrdinaryRouteKey());
        arguments.put("x-message-ttl", rocketMqConfig.getFirstDelayTime());
        */
/**
         * @param name 队列名字
         * @param durable 是否持久化
         * @param exclusive 是否排他
         * @param autoDelete 是否自动删除
         * @param arguments 一些参数
         * *//*

        return new Queue(rocketMqConfig.getFirstDelayQueue(),true,false,false,arguments);
    }

    @Bean
    public Queue declareSecondDelayQueue(){
        Map<String,Object> arguments = new HashMap<>();
        arguments.put("x-dead-letter-exchange", rocketMqConfig.getExchange());
        arguments.put("x-dead-letter-routing-key", rocketMqConfig.getOrdinaryRouteKey());
        arguments.put("x-message-ttl", rocketMqConfig.getSecondDelayTime());
        */
/**
         * @param name 队列名字
         * @param durable 是否持久化
         * @param exclusive 是否排他
         * @param autoDelete 是否自动删除
         * @param arguments 一些参数
         * *//*

        return new Queue(rocketMqConfig.getSecondDelayQueue(),true,false,false,arguments);
    }


    @Bean
    public Binding ordinaryQueueBinding(){
        return new Binding(rocketMqConfig.getOrdinaryQueue(), Binding.DestinationType.QUEUE,
                rocketMqConfig.getExchange(), rocketMqConfig.getOrdinaryRouteKey(),null);
    }

    @Bean
    public Binding firstDelayQueueBinding() {
        return new Binding(rocketMqConfig.getFirstDelayQueue(), Binding.DestinationType.QUEUE,
                rocketMqConfig.getExchange(), rocketMqConfig.getFirstDelayRouteKey(),null);
    }

    @Bean
    public Binding secondDelayQueueBinding() {
        return new Binding(rocketMqConfig.getSecondDelayQueue(), Binding.DestinationType.QUEUE,
                rocketMqConfig.getExchange(), rocketMqConfig.getSecondDelayRouteKey(),null);
    }

}
*/
