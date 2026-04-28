package com.swd.ljdw.protocol.protoGT02.common;

import com.swd.ljdw.protocol.constant.PacketShare;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

/**
 * @author LSY
 * @since 2021/12/15
 */
public class PackageConstant {
    public static final String START_SYMBOL = "*";
    public static final ByteBuf START_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(START_SYMBOL.getBytes(StandardCharsets.UTF_8));
    public static final String END_SYMBOL = "#";
    public static final ByteBuf END_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(END_SYMBOL.getBytes(StandardCharsets.UTF_8));
    public static final String SUPPLIER_NAME = "HQ";
    public static final ByteBuf SUPPLIER_NAME_BYTE_BUF = Unpooled.copiedBuffer(SUPPLIER_NAME.getBytes(StandardCharsets.UTF_8));
    public static final ByteBuf COMMA_BYTE_BUF = Unpooled.copiedBuffer(PacketShare.COMMA.getBytes(StandardCharsets.UTF_8));

    public static final int SUPPLIER_NAME_INDEX = 0;
    public static final int IMEI_INDEX = SUPPLIER_NAME_INDEX + 1;
    public static final int COMM_INDEX = IMEI_INDEX + 1;
    public static final int BODY_INDEX = COMM_INDEX + 1;

    public static final int IMEI_START_INDEX = 3;
    public static final int IMEI_LENGTH = 15;
    public static final int IMEI_END_INDEX = IMEI_START_INDEX + IMEI_LENGTH;
    public static final String IMEI_KEY = "imei";
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf(IMEI_KEY);

    public static final String COMM_KEY = "command";
    public static final AttributeKey<String> COMM_ATTR_KEY = AttributeKey.valueOf(COMM_KEY);

    public static final int GPS_DATA_LENGTH = 10;

    /** 心跳 */
    public static final String HEART_BEAT_COMM = "HTBT";
    /** 心跳 */
    public static final String HEART_BEAT_COMM_EXT = "XT";
    /** 登陆包 */
    public static final String LOGIN_COMM = "V0";
    /** General information */
    public static final String GENERAL_INFORMATION_COMM = "V1";
    /** GPS */
    public static final String GPS_COMM = "V2";
    /** LBS */
    public static final String LBS_COMM = "V3";
    /** Confirm data */
    public static final String CONFIRM_DATA_COMM = "V4";

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyHHmmss");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("ddMMyy");
}
