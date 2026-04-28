package com.swd.ljdw.protocol.config.rabbitmq;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zcone
 */
@Configuration
class RabbitExchangeConfig {
    public static final String GATEWAY_POSITION_EXCHANGE = "gatewayPositionExchange";
    public static final String GATEWAY_POSITION_EXCHANGE_NAME = "ex_gateway_position";
    public static final String GATEWAY_DELAY_EXCHANGE = "gatewayDelayExchange";
    public static final String DELAY_LETTER_PRODUCT_EXCHANGE_NAME = "delay_letter_product_exchange";
    public static final String GATEWAY_VOICE_EXCHANGE = "gatewayVoiceExchange";
    public static final String GATEWAY_VOICE_EXCHANGE_NAME = "ex_gateway_voice";
    public static final String GATEWAY_DELAY_VOICE_CHUNK_FINISHED_EXCHANGE = "gatewayDelayVoiceChunkFinishedExchange";
    public static final String DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE_NAME = "delay_letter_voice_chunk_finished_exchange";
    public static final String GATEWAY_PICTURE_EXCHANGE = "gatewayPictureExchange";
    public static final String GATEWAY_PICTURE_EXCHANGE_NAME = "ex_gateway_picture";
    public static final String GATEWAY_FILE_EXCHANGE = "gatewayFileExchange";
    public static final String GATEWAY_FILE_EXCHANGE_NAME = "ex_gateway_file";
    public static final String GATEWAY_DELAY_FILE_CHUNK_FINISHED_EXCHANGE = "gatewayDelayFileChunkFinishedExchange";
    public static final String DELAY_LETTER_FILE_CHUNK_FINISHED_EXCHANGE_NAME = "delay_letter_file_chunk_finished_exchange";
    public static final String GATEWAY_STATUS_EXCHANGE = "gatewayStatusExchange";
    public static final String GATEWAY_STATUS_EXCHANGE_NAME = "ex_gateway_status";
    public static final String GATEWAY_SCANNER_EXCHANGE = "gatewayScannerExchange";
    public static final String GATEWAY_SCANNER_EXCHANGE_NAME = "ex_gateway_scanner";
    public static final String GATEWAY_TER_EXCHANGE = "gatewayTerExchange";
    public static final String GATEWAY_TER_EXCHANGE_NAME = "swd_ljdw_ter";
    public static final String UP_ORDER_EXCHANGE = "gatewayCmdExchange";
    public static final String UP_ORDER_EXCHANGE_NAME = "up_order";
    public static final String DOWN_ORDER_EXCHANGE = "downOrderExchange";
    public static final String DOWN_ORDER_EXCHANGE_NAME = "down_order";
    public static final String PUNCH_EXCHANGE = "punchExchange";
    public static final String PUNCH_EXCHANGE_NAME = "ex_punch";
    public static final String MERGE_GATEWAY_VOICE_EXCHANGE = "mergeGatewayVoiceExchange";
    public static final String MERGE_GATEWAY_VOICE_EXCHANGE_NAME = "ex_merge_gateway_voice";
    public static final String MERGE_DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE = "mergeDelayLetterVoiceChunkFinishedExchange";
    public static final String MERGE_DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE_NAME = "merge_delay_letter_voice_chunk_finished_exchange";

    @Bean(GATEWAY_POSITION_EXCHANGE)
    public TopicExchange gatewayPositionExchange() {
        return new TopicExchange(GATEWAY_POSITION_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_DELAY_EXCHANGE)
    public TopicExchange delayLetterProductExchange() {
        return new TopicExchange(DELAY_LETTER_PRODUCT_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_VOICE_EXCHANGE)
    public TopicExchange gatewayVoiceExchange() {
        return new TopicExchange(GATEWAY_VOICE_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_DELAY_VOICE_CHUNK_FINISHED_EXCHANGE)
    public TopicExchange delayLetterVoiceChunkFinishedExchange() {
        return new TopicExchange(DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_PICTURE_EXCHANGE)
    public TopicExchange gatewayPictureExchange() {
        return new TopicExchange(GATEWAY_PICTURE_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_FILE_EXCHANGE)
    public TopicExchange gatewayFileExchange() {
        return new TopicExchange(GATEWAY_FILE_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_DELAY_FILE_CHUNK_FINISHED_EXCHANGE)
    public TopicExchange delayLetterFileChunkFinishedExchange() {
        return new TopicExchange(DELAY_LETTER_FILE_CHUNK_FINISHED_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_STATUS_EXCHANGE)
    public TopicExchange gatewayStatusExchange() {
        return new TopicExchange(GATEWAY_STATUS_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_SCANNER_EXCHANGE)
    public TopicExchange gatewayScannerExchange() {
        return new TopicExchange(GATEWAY_SCANNER_EXCHANGE_NAME, false, false);
    }

    @Bean(GATEWAY_TER_EXCHANGE)
    public TopicExchange swdLjdwTerExchange() {
        return new TopicExchange(GATEWAY_TER_EXCHANGE_NAME, false, false);
    }

    @Bean(UP_ORDER_EXCHANGE)
    public TopicExchange upOrderExchange() {
        return new TopicExchange(UP_ORDER_EXCHANGE_NAME, false, false);
    }

    @Bean(DOWN_ORDER_EXCHANGE)
    public TopicExchange downOrderExchange() {
        return new TopicExchange(DOWN_ORDER_EXCHANGE_NAME, false, false);
    }

    @Bean(PUNCH_EXCHANGE)
    public TopicExchange punchExchange() {
        return new TopicExchange(PUNCH_EXCHANGE_NAME, false, false);
    }

    @Bean(MERGE_GATEWAY_VOICE_EXCHANGE)
    public TopicExchange mergeGatewayVoiceExchange() {
        return new TopicExchange(MERGE_GATEWAY_VOICE_EXCHANGE_NAME, false, false);
    }

    @Bean(MERGE_DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE)
    public TopicExchange mergeDelayLetterVoiceChunkFinishedExchange() {
        return new TopicExchange(MERGE_DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE_NAME, false, false);
    }

}
