package com.swd.ljdw.protocol.protoQG.common;

import io.netty.buffer.ByteBuf;
import io.netty.util.AttributeKey;

/**
 * @author LSY
 * @since 2021/12/7
 */
public class PackageConstant {
    /** 开始标识符开始位置 */
    public static final int START_CODE_START_INDEX = 0;
    /** 开始标识符长度 */
    public static final int START_CODE_LENGTH = 1;
    /** 开始标识符结束位置 */
    public static final int START_CODE_END_INDEX = START_CODE_START_INDEX + START_CODE_LENGTH;
    public static final String START_CODE_KEY = "startCode";
    public static final AttributeKey<ByteBuf> START_CODE_ATTR_KEY = AttributeKey.valueOf(START_CODE_KEY);

    /** 命令字开始位置 */
    public static final int COMMAND_START_INDEX = START_CODE_END_INDEX;
    /** 命令字长度 */
    public static final int COMMAND_LENGTH = 1;
    /** 命令字结束位置 */
    public static final int COMMAND_END_INDEX = COMMAND_START_INDEX + COMMAND_LENGTH;
    public static final String COMMAND_KEY = "command";
    public static final AttributeKey<ByteBuf> COMMAND_ATTR_KEY = AttributeKey.valueOf(COMMAND_KEY);

    /** CRC16字段开始位置 */
    public static final int CRC_FIELD_START_INDEX = COMMAND_END_INDEX;
    /** CRC长度 */
    public static final int CRC_LENGTH = 2;
    /** CRC16字段结束位置 */
    public static final int CRC_FIELD_END_INDEX = CRC_FIELD_START_INDEX + CRC_LENGTH;
    /** CRC16校验内容开始位置*/
    public static final int CRC_MSG_START_INDEX = CRC_FIELD_END_INDEX;

    /** 序列号开始位置 */
    public static final int SN_START_INDEX = CRC_FIELD_END_INDEX;
    /** 序列号长度 */
    public static final int SN_LENGTH = 2;
    /** 序列号结束位置 */
    public static final int SN_END_INDEX = SN_START_INDEX + SN_LENGTH;
    public static final String SN_KEY = "serialNumber";
    public static final AttributeKey<ByteBuf> SN_ATTR_KEY = AttributeKey.valueOf(SN_KEY);

    /** 长度字段开始位置 */
    public static final int LENGTH_FIELD_START_INDEX = SN_END_INDEX;
    /** 长度字段长度 */
    public static final int LENGTH_FIELD_LENGTH = 2;
    /** 长度字段结束位置 */
    public static final int LENGTH_FIELD_END_INDEX = LENGTH_FIELD_START_INDEX + LENGTH_FIELD_LENGTH;

    public static final int BODY_START_INDEX = LENGTH_FIELD_END_INDEX;

    /** 成功标识 */
    public static final byte SUCCESS = 0;

    /** 登录验证 */
    public static final Byte LOGIN_COMM = 0x01;

    /** 心跳保持 */
    public static final Byte HEART_BEAT_COMM = 0x02;

    /** 上报单个定位信息 */
    public static final Byte SINGLE_LOCATION_COMM = 0x04;

    /** 上报复合定位信息 */
    public static final Byte MULTI_LOCATION_COMM = 0x05;

    /** 上报复合定位信息 */
    public static final Byte COMPOSITE_LOCATION_COMM = 0x06;

    /** 录音信息 */
    public static final Byte VOICE_UPLOAD_COMM = 0x07;

    /** 上报告警 */
    public static final Byte ALARM_COMM = 0x08;

    /** 指令下发 */
    public static final Byte DIRECTIVE_COMM = 0x09;

    public static final String TXT_AUDIO_MSG = "txtAudioMsg";

    public static final String COMM_DELIMITER = ",";
}
