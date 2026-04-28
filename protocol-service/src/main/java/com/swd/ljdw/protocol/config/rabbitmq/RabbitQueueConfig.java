package com.swd.ljdw.protocol.config.rabbitmq;

import com.swd.ljdw.protocol.constant.MQConstant;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;

/**
 * @author zcone
 */
@Configuration
public class RabbitQueueConfig {
    @Autowired
    private MqConfig mqConfig;
    @Value("topic_order_issue_${protocol.instance-identifier}")
    private String terminalQueue;

    @Autowired
    private ConfigurableListableBeanFactory beanFactory;

    @Autowired
    @Qualifier("defaultRabbitAdmin")
    private RabbitAdmin defaultRabbitAdmin;

    @Autowired
    @Qualifier("positionRabbitAdmin")
    private RabbitAdmin positionRabbitAdmin;

    /** 死信队列和普通队列 */
    public static final String MESSAGE_TTL_ENTITY = "x-message-ttl";
    public static final String DEAD_LETTER_EXCHANGE_ENTITY = "x-dead-letter-exchange";
    public static final String DEAD_LETTER_ROUTING_KEY_ENTITY = "x-dead-letter-routing-key";

    public static final String GATEWAY_POSITION_QUEUE = "gatewayPositionQueue";
    public static final String GATEWAY_POSITION_QUEUE_NAME = "gateway_position";
    public static final String DELAY_LETTER_EXCHANGE = "delay_letter_exchange";
    public static final String DELAY_LETTER_COMMAND_QUEUE = "delay_letter_command_queue";
    public static final String DELAY_3S_QUEUE = "delay3sQueue";
    public static final String DELAY_3S_QUEUE_NAME = "delay_3s_queue";
    public static final String GATEWAY_VOICE_QUEUE = "gatewayVoiceQueue";
    public static final String GATEWAY_VOICE_QUEUE_NAME = "gateway_voice";
    public static final String DELAY_VOICE_CHUNK_FINISHED_QUEUE = "delayVoiceChunkFinishedQueue";
    public static final String DELAY_VOICE_CHUNK_FINISHED_QUEUE_NAME = "delay_voice_chunk_finished_queue";
    public static final String DELAY_GATEWAY_VOICE_QUEUE = "ex_gateway_voice";
    public static final String GATEWAY_PICTURE_QUEUE = "gatewayPictureQueue";
    public static final String GATEWAY_PICTURE_QUEUE_NAME = "gateway_picture";
    public static final String DELAY_FILE_CHUNK_FINISHED_QUEUE = "delayFileChunkFinishedQueue";
    public static final String DELAY_FILE_CHUNK_FINISHED_QUEUE_NAME = "delay_file_chunk_finished_queue";
    public static final String DELAY_GATEWAY_FILE_QUEUE = "ex_gateway_file";
    public static final String GATEWAY_STATUS_QUEUE = "gatewayStatusQueue";
    public static final String GATEWAY_STATUS_QUEUE_NAME = "gateway_status";
    public static final String GATEWAY_SCANNER_QUEUE = "gatewayScannerQueue";
    public static final String GATEWAY_SCANNER_QUEUE_NAME = "gateway_scanner";
    public static final String TER_MSG_QUEUE = "terMsgQueue";
    public static final String TER_MSG_QUEUE_NAME = "ter_msg";
    public static final String UP_ORDER_QUEUE = "swdLjdwWebClientQueue";
    public static final String UP_ORDER_QUEUE_NAME = "swd_ljdw_web_client_01";
    public static final String DOWN_ORDER_QUEUE = "downOrderQueue";
    public static final String MERGE_GATEWAY_VOICE_QUEUE = "mergeGatewayVoiceQueue";
    public static final String MERGE_GATEWAY_VOICE_QUEUE_NAME = "merge_gateway_voice";
    public static final String MERGE_DELAY_VOICE_CHUNK_FINISHED_QUEUE = "mergeDelayVoiceChunkFinishedQueue";
    public static final String MERGE_DELAY_VOICE_CHUNK_FINISHED_QUEUE_NAME = "merge_delay_voice_chunk_finished_queue";
    public static final String DELAY_MERGE_GATEWAY_VOICE_QUEUE = "ex_merge_gateway_voice";

    @Bean(GATEWAY_POSITION_QUEUE)
    public List<Queue> gatewayPositionQueue() {
        return getVerNodeCntQueues(GATEWAY_POSITION_QUEUE_NAME, positionRabbitAdmin);
    }

    @Bean(DELAY_3S_QUEUE)
    public Queue delay3sQueue() {
        Map<String, Object> args = new HashMap<>(3);
        args.put(MESSAGE_TTL_ENTITY, 3000);
        args.put(DEAD_LETTER_EXCHANGE_ENTITY, DELAY_LETTER_EXCHANGE);
        args.put(DEAD_LETTER_ROUTING_KEY_ENTITY, DELAY_LETTER_COMMAND_QUEUE);
        return new Queue(DELAY_3S_QUEUE_NAME, true, false, false, args);
    }

    @Bean(GATEWAY_VOICE_QUEUE)
    public List<Queue> gatewayVoiceQueue() {
        return getVerNodeCntQueues(GATEWAY_VOICE_QUEUE_NAME);
    }

    @Bean(DELAY_VOICE_CHUNK_FINISHED_QUEUE)
    public Queue gatewayDelayVoiceChunkFinishedQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put(MESSAGE_TTL_ENTITY, 500);
        args.put(DEAD_LETTER_EXCHANGE_ENTITY, DELAY_GATEWAY_VOICE_QUEUE);
        return new Queue(DELAY_VOICE_CHUNK_FINISHED_QUEUE_NAME, true, false, false, args);
    }

    @Bean(GATEWAY_PICTURE_QUEUE)
    public List<Queue> gatewayPictureQueue() {
        return getVerNodeCntQueues(GATEWAY_PICTURE_QUEUE_NAME);
    }

    @Bean(DELAY_FILE_CHUNK_FINISHED_QUEUE)
    public Queue gatewayDelayFileChunkFinishedQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put(MESSAGE_TTL_ENTITY, 500);
        args.put(DEAD_LETTER_EXCHANGE_ENTITY, DELAY_GATEWAY_FILE_QUEUE);
        return new Queue(DELAY_FILE_CHUNK_FINISHED_QUEUE_NAME, true, false, false, args);
    }

    @Bean(GATEWAY_STATUS_QUEUE)
    public List<Queue> gatewayStatusQueue() {
        return getVerNodeCntQueues(GATEWAY_STATUS_QUEUE_NAME);
    }

    @Bean(GATEWAY_SCANNER_QUEUE)
    public List<Queue> gatewayScannerQueue() {
        return getVerNodeCntQueues(GATEWAY_SCANNER_QUEUE_NAME);
    }

    @Bean(TER_MSG_QUEUE)
    public Queue terMsgQueue() {
        return QueueBuilder
                .durable(TER_MSG_QUEUE_NAME)
                .quorum()
                .build();
    }

    @Bean(UP_ORDER_QUEUE)
    public Queue upOrderQueue() {
        return QueueBuilder
                .durable(UP_ORDER_QUEUE_NAME)
                .quorum()
                .build();
    }

    @Bean(DOWN_ORDER_QUEUE)
    public Queue downOrderQueue() {
        return QueueBuilder
                .durable(terminalQueue)
                .quorum()
                .build();
    }

    @Bean(MERGE_GATEWAY_VOICE_QUEUE)
    public List<Queue> mergeGatewayVoiceQueue() {
        return getVerNodeCntQueues(MERGE_GATEWAY_VOICE_QUEUE_NAME);
    }

    @Bean(MERGE_DELAY_VOICE_CHUNK_FINISHED_QUEUE)
    public Queue mergeDelayVoiceChunkFinishedQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put(MESSAGE_TTL_ENTITY, 500);
        args.put(DEAD_LETTER_EXCHANGE_ENTITY, DELAY_MERGE_GATEWAY_VOICE_QUEUE);
        return new Queue(MERGE_DELAY_VOICE_CHUNK_FINISHED_QUEUE_NAME, true, false, false, args);
    }

    private List<Queue> getVerNodeCntQueues(String queueName) {
        return getVerNodeCntQueues(queueName, null);
    }

    private List<Queue> getVerNodeCntQueues(String queueName, RabbitAdmin rabbitAdmin) {
        rabbitAdmin = Optional.ofNullable(rabbitAdmin).orElse(defaultRabbitAdmin);
        List<Queue> queues = new LinkedList<>();
        for (int i = 0; i < mqConfig.getNodeCnt(); i++) {
            Queue queue = QueueBuilder
                    .durable(queueName + MQConstant.DOT + mqConfig.getVer() + MQConstant.DOT + i)
                    .quorum()
                    .build();
            queues.add(queue);
            beanFactory.registerSingleton(queue.getName(), queue);
            rabbitAdmin.declareQueue(queue);
        }
        return queues;
    }

}
