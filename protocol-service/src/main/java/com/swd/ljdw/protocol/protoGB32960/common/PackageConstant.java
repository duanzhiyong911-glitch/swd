package com.swd.ljdw.protocol.protoGB32960.common;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;

/**
 * GB32960协议常量定义
 *
 * @author ch
 * @since 2025/9/10
 */
public class PackageConstant {

    /**
     * 起始符
     **/
    public static final byte START_DELIMITER_1 = 0x23;
    public static final byte START_DELIMITER_2 = 0x23;
    public static final ByteBuf START_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(new byte[]{START_DELIMITER_1, START_DELIMITER_2});

    /**
     * 最小数据包长度
     **/
    public static final int MIN_PACKET_LENGTH = 25;

    /**
     * 起始符索引
     **/
    public static final int START_DELIMITER_INDEX = 0;
    /**
     * 起始符长度
     **/
    public static final int START_DELIMITER_LENGTH = 2;
    /**
     * 命令标识索引
     **/
    public static final int MSG_ID_INDEX = START_DELIMITER_INDEX + START_DELIMITER_LENGTH;
    /**
     * 命令标识长度
     */
    public static final int MSG_ID_LENGTH = 1;

    /**
     * 应答标志索引
     **/
    public static final int RESPONSE_FLAG_INDEX = MSG_ID_INDEX + MSG_ID_LENGTH;
    /**
     * 应答标志长度
     **/
    public static final int RESPONSE_FLAG_LENGTH = 1;

    /**
     * 终端手机号索引
     */
    public static final int UNIQUE_IDENTIFIER_INDEX = RESPONSE_FLAG_INDEX + RESPONSE_FLAG_LENGTH;
    /**
     * 终端手机号长度
     */
    public static final int UNIQUE_IDENTIFIER_LENGTH = 17;

    /**
     * 数据加密方式索引
     **/
    public static final int ENCRYPTION_METHOD_INDEX = UNIQUE_IDENTIFIER_INDEX + UNIQUE_IDENTIFIER_LENGTH;
    /**
     * 数据加密方式长度
     **/
    public static final int ENCRYPTION_METHOD_LENGTH = 1;

    /**
     * 数据单元长度索引
     **/
    public static final int DATA_UNIT_LENGTH_INDEX = ENCRYPTION_METHOD_INDEX + ENCRYPTION_METHOD_LENGTH;

    /**
     * 数据单元长度长度
     **/
    public static final int DATA_UNIT_LENGTH_LENGTH = 2;

    /**
     * 数据单元索引
     **/
    public static final int DATA_UNIT_INDEX = DATA_UNIT_LENGTH_INDEX + DATA_UNIT_LENGTH_LENGTH;

    /**
     * 校验码长度
     **/
    public static final int CHECKSUM_LENGTH = 1;

    /**
     * 命令标识定义
     **/
    // 车辆登入
    public static final int VEHICLE_LOGIN = 0x01;
    // 实时信息上报
    public static final int REAL_TIME_INFO = 0x02;
    // 补发信息上报
    public static final int RESEND_INFO = 0x03;
    // 车辆登出
    public static final int VEHICLE_LOGOUT = 0x04;
    // 心跳
    public static final int HEART_BEATS = 0x07;

    // 指令消息回复
    public static final int CUSTOM_COMMAND_MSG_RESP = 0xC0;

    // 自定义指令命令字
    public static final int CUSTOM_COMMAND = 0xC0;

    // 查询命令
    public static final int QUERY_COMMANDS = 0x08;



    /**
     * 应答标志定义
     **/
    public static final int RESPONSE_SUCCESS = 0x01;
    public static final int RESPONSE_ERROR = 0x02;
    public static final int RESPONSE_VIN_DUPLICATE = 0x03;
    public static final int COMMAND = 0xFE;

    /**
     * 数据单元加密方式
     **/
    public static final int ENCRYPTION_NONE = 0x01;
    public static final int ENCRYPTION_RSA = 0x02;
    public static final int ENCRYPTION_AES128 = 0x03;
    public static final int ENCRYPTION_INVALID = 0xFF;

    /**
     * 数据类型定义
     **/
    public static final int DATA_TYPE_VEHICLE = 0x01; // 整车数据
    public static final int DATA_TYPE_MOTOR = 0x02; // 驱动电机数据
    public static final int DATA_TYPE_FUEL_CELL = 0x03; // 燃料电池数据
    public static final int DATA_TYPE_ENGINE = 0x04; // 发动机数据
    public static final int DATA_TYPE_LOCATION = 0x05; // 车辆位置数据
    public static final int DATA_TYPE_EXTREME = 0x06; // 极值数据
    public static final int DATA_TYPE_ALARM = 0x07; // 报警数据

    public static final AttributeKey<ByteBuf> MSG_ID_ATTR_KEY = AttributeKey.valueOf("MSG_ID");
    public static final AttributeKey<ByteBuf> RESP_FLAG_ATTR_KEY = AttributeKey.valueOf("RESP_FLAG_ATTR_KEY");
    public static final AttributeKey<ByteBuf> PHONE_NUM_ATTR_KEY = AttributeKey.valueOf("PHONE_NUM");
    public static final AttributeKey<ByteBuf> ENCRYPTION_METHOD_ATTR_KEY = AttributeKey.valueOf("ENCRYPTION_METHOD_ATTR_KEY");
    public static final AttributeKey<ByteBuf> DATA_UNIT_LENGTH_ATTR_KEY = AttributeKey.valueOf("DATA_UNIT_LENGTH_ATTR_KEY");
    public static final AttributeKey<ByteBuf> DATA_UNIT_ATTR_KEY = AttributeKey.valueOf("DATA_UNIT_ATTR_KEY");



}
