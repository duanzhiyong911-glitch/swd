package com.swd.ljdw.protocol.config.rabbitmq;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zcone
 */
@Configuration
class RabbitTemplateConfig {
    public static final String AMQP_TEMPLATE_GATEWAY_POSITION = "gatewayPosition";
    public static final String AMQP_TEMPLATE_GATEWAY_DELAY = "gatewayDelay";
    public static final String AMQP_TEMPLATE_GATEWAY_VOICE = "gatewayVoice";
    public static final String AMQP_TEMPLATE_GATEWAY_DELAY_VOICE_CHUNK_FINISHED = "gatewayDelayVoiceChunkFinished";
    public static final String AMQP_TEMPLATE_GATEWAY_PICTURE = "gatewayPicture";
    public static final String AMQP_TEMPLATE_GATEWAY_FILE = "gatewayFile";
    public static final String AMQP_TEMPLATE_GATEWAY_DELAY_FILE_CHUNK_FINISHED = "gatewayDelayFileChunkFinished";
    public static final String AMQP_TEMPLATE_GATEWAY_STATUS = "gatewayStatus";
    public static final String AMQP_TEMPLATE_GATEWAY_SCANNER = "gatewayScanner";
    public static final String AMQP_TEMPLATE_GATEWAY_TER = "gatewayTer";
    public static final String AMQP_TEMPLATE_UP_ORDER = "gatewayCmd";
    public static final String AMQP_TEMPLATE_DOWN_ORDER = "amqpTemplateDown";
    public static final String AMQP_TEMPLATE_PUNCH = "gatewayPunch";
    public static final String AMQP_TEMPLATE_MERGE_GATEWAY_VOICE = "mergeGatewayVoice";
    public static final String AMQP_TEMPLATE_MERGE_GATEWAY_DELAY_VOICE_CHUNK_FINISHED = "mergeGatewayDelayVoiceChunkFinished";

    @Bean(AMQP_TEMPLATE_GATEWAY_POSITION)
    public AmqpTemplate amqpTemplateGatewayPosition(@Qualifier(RabbitConnectionFactoryConfig.POSITION_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_POSITION_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_DELAY)
    public AmqpTemplate amqpTemplateGatewayDelay(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.DELAY_LETTER_PRODUCT_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_VOICE)
    public AmqpTemplate amqpTemplateGatewayVoice(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_VOICE_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_DELAY_VOICE_CHUNK_FINISHED)
    public AmqpTemplate amqpTemplateGatewayDelayVoiceChunkFinished(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_PICTURE)
    public AmqpTemplate amqpTemplateGatewayPicture(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_PICTURE_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_FILE)
    public AmqpTemplate amqpTemplateGatewayFile(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_FILE_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_DELAY_FILE_CHUNK_FINISHED)
    public AmqpTemplate amqpTemplateGatewayDelayFileChunkFinished(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.DELAY_LETTER_FILE_CHUNK_FINISHED_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_STATUS)
    public AmqpTemplate amqpTemplateGatewayStatus(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_STATUS_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_SCANNER)
    public AmqpTemplate amqpTemplateGatewayScanner(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_SCANNER_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_GATEWAY_TER)
    public AmqpTemplate amqpTemplateTerMsg(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.GATEWAY_TER_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_UP_ORDER)
    public AmqpTemplate amqpTemplateUpOrder(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.UP_ORDER_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_DOWN_ORDER)
    public AmqpTemplate amqpTemplateDownOrder(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.DOWN_ORDER_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_PUNCH)
    public AmqpTemplate amqpTemplatePunch(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.PUNCH_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_MERGE_GATEWAY_VOICE)
    public AmqpTemplate amqpTemplateMergeGatewayVoice(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.MERGE_GATEWAY_VOICE_EXCHANGE_NAME);
        return rabbitTemplate;
    }

    @Bean(AMQP_TEMPLATE_MERGE_GATEWAY_DELAY_VOICE_CHUNK_FINISHED)
    public AmqpTemplate amqpTemplateMergeGatewayDelayVoiceChunkFinished(@Qualifier(RabbitConnectionFactoryConfig.DEFAULT_CONNECTION_FACTORY) ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(RabbitExchangeConfig.MERGE_DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE_NAME);
        return rabbitTemplate;
    }

}
