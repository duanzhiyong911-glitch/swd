package com.swd.ljdw.multimedia.constant;

/**
 * @author Jaffer
 */
public class RocketMqConstant {

    /**
     * 录音消息主题
     */
    public static final String TOPIC_GATEWAY_VOICE = "topic_gateway_voice";

    /**
     * 录音消息分组
     */
    public static final String GROUP_GATEWAY_VOICE = "group_gateway_voice";


    /**
     * 文件消息主题
     */
    public static final String TOPIC_GATEWAY_FILE = "topic_gateway_file";

    /**
     * 文件消息分组
     */
    public static final String GROUP_GATEWAY_FILE = "group_gateway_file";

    /**
     * 文件上传完成消息主题
     */
    public static final String TOPIC_GATEWAY_FILE_UPLOAD_FINISHED = "topic_gateway_file_upload_finished";
    /**
     * 文件上传完成消息分组
     */
    public static final String GROUP_GATEWAY_FILE_UPLOAD_FINISHED = "group_gateway_file_upload_finished";


    /**
     * 附件消息主题
     */
    public static final String TOPIC_GATEWAY_PICTURE = "topic_gateway_picture";

    /**
     * 附件消息分组
     */
    public static final String GROUP_GATEWAY_PICTURE = "group_gateway_picture";

    /**
     * C端，录音扣除时长
     */
    public static final String TOPIC_CLIENT_VOICE_TOTAL_TIME = "topic_client_voice_total_time";

}
