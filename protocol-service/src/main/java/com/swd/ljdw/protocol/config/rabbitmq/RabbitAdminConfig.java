package com.swd.ljdw.protocol.config.rabbitmq;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * @author zcone
 */
@Configuration
public class RabbitAdminConfig {

    @Bean
    @Primary
    public RabbitAdmin defaultRabbitAdmin(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public RabbitAdmin positionRabbitAdmin(@Qualifier(RabbitConnectionFactoryConfig.POSITION_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

}
