package com.swd.ljdw.multimedia.constant;

/**
 * @author admin
 */
public class MQConstant {

    public static final Integer QUEUE_VOICE_ID = 200;
    public static final Integer QUEUE_VOICE_CHUNK_ID = 201;
    public static final Integer QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID = 202;

    public static final Integer QUEUE_MERGE_VOICE_ID = 200;
    public static final Integer QUEUE_MERGE_VOICE_EVENT_ID = 203;
    /**
     * 普通录音消息id
     */
    public static final Integer QUEUE_GENERAL_VOICE_ID = 203;
    /**
     * 高清录音消息id
     */
    public static final Integer QUEUE_HD_VOICE_ID = 204;
    /**
     * B端扣除录音余额队列
     */
    public static final String QUEUE_VOICE_TOTAL_TIME = "voice_total_time";
    /**
     * C端扣除录音余额队列
     */
    public static final String QUEUE_CLIENT_VOICE_TOTAL_TIME = "client_voice_total_time";

    public static final Integer QUEUE_PICTURE_ID = 500;

    /**
     * 远程控制回复
     */
    public static final int MQ_MSG_ID_CONTROL_DOWN_RSP = -1001;

    /**
     * -------------------------------------------------推送台湾Mq_MsgId-----------------------------------------------
     */
    public static final int MQ_MSG_ID_FILE_BATCH = 3001;
    public static final int MQ_MSG_ID_FILE_DATA = 3002;
    public static final int MQ_MSG_ID_FILE_UPLOAD_FINISHED = 3003;
    public static final int MQ_MSG_ID_FILE_CHUNK = 3004;
    public static final int MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED = 3005;
    public static final int MQ_MSG_ID_FILE_VIDEO_UPLOAD_FINISHED = 3006;

    /**
     * 发送到web队列
     */
    public static final String CMD_RESP_QUEUE = "swd_ljdw_web_client_01";

    public static final String DOT = ".";
}
