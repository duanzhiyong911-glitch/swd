//package com.swd.ljdw.multimedia.config;
//
//import com.swd.ljdw.multimedia.constant.MQConstant;
//import org.springframework.amqp.core.Queue;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * @author LSY
// * @since 2023/3/13
// */
//@Configuration
//public class RabbitQueueConfig {
//    @Autowired
//    private MqConfig mqConfig;
//
//    public static final String GATEWAY_VOICE_QUEUE = "gatewayVoiceQueue";
//    public static final String GATEWAY_VOICE_QUEUE_NAME = "gateway_voice";
//    public static final String GATEWAY_PICTURE_QUEUE = "gatewayPictureQueue";
//    public static final String GATEWAY_PICTURE_QUEUE_NAME = "gateway_picture";
//    public static final String GATEWAY_FILE_QUEUE = "gatewayFileQueue";
//    public static final String GATEWAY_FILE_QUEUE_NAME = "gateway_file";
//    public static final String VOICE_DOWNLOAD_TASK_QUEUE = "voiceDownloadTaskQueue";
//    public static final String VOICE_DOWNLOAD_TASK_QUEUE_NAME = "voice_download_task";
//
//
//
//    @Bean(GATEWAY_VOICE_QUEUE)
//    public Queue gatewayVoiceQueue() {
//        return new Queue(getConsistentHashingQueueName(GATEWAY_VOICE_QUEUE_NAME), true, false, false);
//    }
//
//    @Bean(GATEWAY_PICTURE_QUEUE)
//    public Queue gatewayPictureQueue() {
//        return new Queue(getConsistentHashingQueueName(GATEWAY_PICTURE_QUEUE_NAME), true, false, false);
//    }
//
//    @Bean(GATEWAY_FILE_QUEUE)
//    public Queue gatewayFileQueue() {
//        return new Queue(GATEWAY_FILE_QUEUE_NAME, true, false, false);
//    }
//
//
//    private String getConsistentHashingQueueName(String queueName) {
//        return queueName + MQConstant.DOT + mqConfig.getVer() + MQConstant.DOT + mqConfig.getNodeId();
//    }
//
//    @Bean(VOICE_DOWNLOAD_TASK_QUEUE)
//    public Queue voiceDownloadTaskQueue() {
//        return new Queue(VOICE_DOWNLOAD_TASK_QUEUE_NAME, true, false, false);
//    }
//
//}
