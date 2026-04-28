//package com.swd.ljdw.multimedia.config;
//
//import com.swd.ljdw.multimedia.MultimediaApplication;
//import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
//import org.springframework.amqp.rabbit.connection.ConnectionFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//
///**
// * @author LSY
// * @since 2023/3/13
// */
//@Configuration
//class RabbitConnectionFactoryConfig {
//    @Value("${spring.rabbitmq.host}")
//    private String host;
//    @Value("${spring.rabbitmq.username}")
//    private String username;
//    @Value("${spring.rabbitmq.password}")
//    private String password;
//    @Value("${spring.rabbitmq.virtual-host}")
//    private String virtualHost;
//
//    public static final String DEFAULT_CONNECTION_FACTORY = MultimediaApplication.APPLICATION_NAME + "." + "defaultConnectionFactory";
//
//
//    @Primary
//    @Bean(DEFAULT_CONNECTION_FACTORY)
//    public ConnectionFactory defaultConnectionFactory() {
//        CachingConnectionFactory connectionFactory = new CachingConnectionFactory();
//        connectionFactory.setHost(host);
//        connectionFactory.setUsername(username);
//        connectionFactory.setPassword(password);
//        connectionFactory.setVirtualHost(virtualHost);
//        return connectionFactory;
//    }
//
//
//
//}
