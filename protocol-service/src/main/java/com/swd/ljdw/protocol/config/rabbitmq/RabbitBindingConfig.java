package com.swd.ljdw.protocol.config.rabbitmq;

import com.swd.ljdw.protocol.constant.MQConstant;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Configuration
public class RabbitBindingConfig {
    @Autowired
    private MqConfig mqConfig;
    @Value("topic_order_issue_${protocol.instance-identifier}")
    private String terminalQueue;

    @Autowired
    private ConfigurableListableBeanFactory beanFactory;

    @Autowired
    private RabbitAdmin defaultRabbitAdmin;

    @Autowired
    private RabbitAdmin positionRabbitAdmin;

    public static final String GATEWAY_RFID_PUNCH_PATTERN = "rfid_punch";
    public static final String GATEWAY_QUEUE_FILE_PATTERN = "gateway_file";
    public static final String GATEWAY_POSITION_PATTERN = "gateway_position";
    public static final String DELAY_3S_QUEUE_PATTERN = "delay_3s_queue";
    public static final String GATEWAY_VOICE_PATTERN = "gateway_voice";
    public static final String GATEWAY_DELAY_VOICE_CHUNK_FINISHED_PATTERN = "#";
    public static final String GATEWAY_PICTURE_PATTERN = "gateway_picture";
    public static final String GATEWAY_DELAY_FILE_CHUNK_FINISHED_PATTERN = "#";
    public static final String GATEWAY_STATUS_PATTERN = "gateway_status";
    public static final String GATEWAY_SCANNER_PATTERN = "gateway_scanner";
    public static final String TER_MSG_PATTERN = "ter_msg";
    public static final String UP_ORDER_PATTERN = "swd_ljdw_web_client_01";
    public static final String DOWN_ORDER_BROADCAST_PATTERN = "broadcast";
    public static final String MERGE_GATEWAY_VOICE_PATTERN = "merge_gateway_voice";
    public static final String MERGE_GATEWAY_DELAY_VOICE_CHUNK_FINISHED_PATTERN = "#";

    @Bean
    public List<Binding> gatewayPositionBinding(@Qualifier(RabbitQueueConfig.GATEWAY_POSITION_QUEUE) List<Queue> queues,
                                                @Qualifier(RabbitExchangeConfig.GATEWAY_POSITION_EXCHANGE) TopicExchange exchange) {
        return getVerNodeCntBindings(queues, exchange, GATEWAY_POSITION_PATTERN, positionRabbitAdmin);
    }

    @Bean
    public Binding delay3sQueueBinding(@Qualifier(RabbitQueueConfig.DELAY_3S_QUEUE) Queue queue,
                                       @Qualifier(RabbitExchangeConfig.GATEWAY_DELAY_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(DELAY_3S_QUEUE_PATTERN);
    }

    @Bean
    public List<Binding> gatewayVoiceBinding(@Qualifier(RabbitQueueConfig.GATEWAY_VOICE_QUEUE) List<Queue> queues,
                                             @Qualifier(RabbitExchangeConfig.GATEWAY_VOICE_EXCHANGE) TopicExchange exchange) {
        return getVerNodeCntBindings(queues, exchange, GATEWAY_VOICE_PATTERN);
    }

    @Bean
    public Binding gatewayDelayVoiceChunkFinishedBinding(@Qualifier(RabbitQueueConfig.DELAY_VOICE_CHUNK_FINISHED_QUEUE) Queue queue,
                                                         @Qualifier(RabbitExchangeConfig.GATEWAY_DELAY_VOICE_CHUNK_FINISHED_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(GATEWAY_DELAY_VOICE_CHUNK_FINISHED_PATTERN);
    }

    @Bean
    public List<Binding> gatewayPictureBinding(@Qualifier(RabbitQueueConfig.GATEWAY_PICTURE_QUEUE) List<Queue> queues,
                                               @Qualifier(RabbitExchangeConfig.GATEWAY_PICTURE_EXCHANGE) TopicExchange exchange) {
        return getVerNodeCntBindings(queues, exchange, GATEWAY_PICTURE_PATTERN);
    }

    @Bean
    public Binding gatewayDelayFileChunkFinishedBinding(@Qualifier(RabbitQueueConfig.DELAY_FILE_CHUNK_FINISHED_QUEUE) Queue queue,
                                                        @Qualifier(RabbitExchangeConfig.GATEWAY_DELAY_FILE_CHUNK_FINISHED_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(GATEWAY_DELAY_FILE_CHUNK_FINISHED_PATTERN);
    }

    @Bean
    public List<Binding> gatewayStatusBinding(@Qualifier(RabbitQueueConfig.GATEWAY_STATUS_QUEUE) List<Queue> queues,
                                              @Qualifier(RabbitExchangeConfig.GATEWAY_STATUS_EXCHANGE) TopicExchange exchange) {
        return getVerNodeCntBindings(queues, exchange, GATEWAY_STATUS_PATTERN);
    }

    @Bean
    public List<Binding> gatewayScannerBinding(@Qualifier(RabbitQueueConfig.GATEWAY_SCANNER_QUEUE) List<Queue> queues,
                                               @Qualifier(RabbitExchangeConfig.GATEWAY_SCANNER_EXCHANGE) TopicExchange exchange) {
        return getVerNodeCntBindings(queues, exchange, GATEWAY_SCANNER_PATTERN);
    }

    @Bean
    public Binding terMsgBinding(@Qualifier(RabbitQueueConfig.TER_MSG_QUEUE) Queue queue,
                                 @Qualifier(RabbitExchangeConfig.GATEWAY_TER_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(TER_MSG_PATTERN);
    }

    @Bean
    public Binding upOrderBinding(@Qualifier(RabbitQueueConfig.UP_ORDER_QUEUE) Queue queue,
                                  @Qualifier(RabbitExchangeConfig.UP_ORDER_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(UP_ORDER_PATTERN);
    }

    @Bean
    public Binding downOrderBinding_terminal_queue(@Qualifier(RabbitQueueConfig.DOWN_ORDER_QUEUE) Queue queue,
                                                   @Qualifier(RabbitExchangeConfig.DOWN_ORDER_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(terminalQueue);
    }

    @Bean
    public Binding downOrderBinding_broadcast(@Qualifier(RabbitQueueConfig.DOWN_ORDER_QUEUE) Queue queue,
                                              @Qualifier(RabbitExchangeConfig.DOWN_ORDER_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(DOWN_ORDER_BROADCAST_PATTERN);
    }

    @Bean
    public List<Binding> mergeGatewayVoiceBinding(@Qualifier(RabbitQueueConfig.MERGE_GATEWAY_VOICE_QUEUE) List<Queue> queues,
                                                  @Qualifier(RabbitExchangeConfig.MERGE_GATEWAY_VOICE_EXCHANGE) TopicExchange exchange) {
        return getVerNodeCntBindings(queues, exchange, MERGE_GATEWAY_VOICE_PATTERN);
    }

    @Bean
    public Binding mergeGatewayDelayVoiceChunkFinishedBinding(@Qualifier(RabbitQueueConfig.MERGE_DELAY_VOICE_CHUNK_FINISHED_QUEUE) Queue queue,
                                                              @Qualifier(RabbitExchangeConfig.MERGE_DELAY_LETTER_VOICE_CHUNK_FINISHED_EXCHANGE) TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(MERGE_GATEWAY_DELAY_VOICE_CHUNK_FINISHED_PATTERN);
    }

    private List<Binding> getVerNodeCntBindings(List<Queue> queues, TopicExchange exchange, String pattern) {
        return getVerNodeCntBindings(queues, exchange, pattern, null);
    }

    private List<Binding> getVerNodeCntBindings(List<Queue> queues, TopicExchange exchange, String pattern, RabbitAdmin rabbitAdmin) {
        rabbitAdmin = Optional.ofNullable(rabbitAdmin).orElse(defaultRabbitAdmin);
        List<Binding> bindings = new LinkedList<>();
        for (int i = 0; i < mqConfig.getNodeCnt(); i++) {
            Queue queue = queues.get(i);
            Binding binding = BindingBuilder.bind(queue)
                    .to(exchange)
                    .with(pattern + MQConstant.DOT + mqConfig.getVer() + MQConstant.DOT + i + MQConstant.DOT + "*");
            bindings.add(binding);
            beanFactory.registerSingleton(queue.getName() + "_binding", binding);
            rabbitAdmin.declareBinding(binding);
        }
        return bindings;
    }


}
