package com.swd.ljdw.protocol.protoTianqi.common;

import io.netty.util.AttributeKey;

/**
 * GB32960协议常量定义
 *
 * @author ch
 * @since 2025/9/10
 */
public class PackageConstant {


    /**
     * 最小数据包长度
     **/
    public static final int MIN_PACKET_LENGTH = 28;

    /**
     * 报文总长度索引
     **/
    public static final int TOTAL_PACKET_LENGTH_INDEX = 0;
    /**
     * 报文总长度长度
     **/
    public static final int TOTAL_PACKET_LENGTH_LENGTH = 4;
    /**
     * 请求命令编码索引
     **/
    public static final int REQUEST_COMMAND_ENCODING_INDEX = TOTAL_PACKET_LENGTH_INDEX + TOTAL_PACKET_LENGTH_LENGTH;
    /**
     * 请求命令编码长度
     **/
    public static final int REQUEST_COMMAND_ENCODING_LENGTH = 1;

    /**
     * token 索引
     **/
    public static final int TOKEN_INDEX = REQUEST_COMMAND_ENCODING_INDEX + REQUEST_COMMAND_ENCODING_LENGTH;
    /**
     * token 长度
     **/
    public static final int TOKEN_LENGTH = 20;

    /**
     * 消息 id 长度 索引
     **/
    public static final int MSG_ID_LEN_INDEX = TOKEN_INDEX + TOKEN_LENGTH;
    /**
     * 消息 id 长度 长度
     **/
    public static final int MSG_ID_LEN_LENGTH = 1;


    /**
     * 内容 索引
     **/
    public static final int MSG_ID_INDEX = MSG_ID_LEN_INDEX + MSG_ID_LEN_LENGTH;


    /**
     * 内容 长度
     **/
    public static final int CONTENT_LENGTH = 2;

    /**
     * 报文上传指令
     **/
    // 报文上传指令
    public static final int MESSAGE_UPLOAD_COMMAND = 0x01;


    /**
     * 报文上传响应指令
     **/
    public static final int MESSAGE_UPLOAD_RESP_COMMAND = 0x81;

    public static final String SATELLITE_MODULE_ID = "satelliteId";


    public static final String IMEI_KEY = "IMEI";
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf(IMEI_KEY);

}
