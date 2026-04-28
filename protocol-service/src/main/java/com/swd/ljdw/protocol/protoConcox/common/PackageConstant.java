package com.swd.ljdw.protocol.protoConcox.common;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;

/**
 * @author LSY
 * @since 2022/1/10
 */
public class PackageConstant {
    public static final byte[] START_SYMBOL_7878 = {0x78,0x78};
    public static final String START_SYMBOL_7878_HEXDUMP = ByteBufUtil.hexDump(PackageConstant.START_SYMBOL_7878);
    public static final byte[] START_SYMBOL_7979 = {0x79,0x79};
    public static final String START_SYMBOL_7979_HEXDUMP = ByteBufUtil.hexDump(PackageConstant.START_SYMBOL_7979);
    public static final ByteBuf[] START_SYMBOLS = {Unpooled.copiedBuffer(PackageConstant.START_SYMBOL_7878), Unpooled.copiedBuffer(PackageConstant.START_SYMBOL_7979)};
    public static final ByteBuf DIRECTIVE_MAG_START_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(START_SYMBOL_7878);
    public static final byte[] END_SYMBOL = {0x0D,0x0A};
    public static final ByteBuf[] END_SYMBOLS = {Unpooled.copiedBuffer(PackageConstant.END_SYMBOL), Unpooled.copiedBuffer(PackageConstant.END_SYMBOL)};
    public static final ByteBuf END_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(END_SYMBOL);

    public static final int START_CODE_START_INDEX = 0;
    public static final int START_CODE_LENGTH = 2;
    public static final int START_CODE_END_INDEX = START_CODE_START_INDEX + START_CODE_LENGTH;
    public static final String START_CODE_KEY = "startCode";
    public static final AttributeKey<ByteBuf> START_CODE_ATTR_KEY = AttributeKey.valueOf(START_CODE_KEY);

    public static final String IS_START_BY_7878_KEY = "isStartBy7878";
    public static final AttributeKey<Boolean> IS_START_BY_7878_ATTR_KEY = AttributeKey.valueOf(IS_START_BY_7878_KEY);

    public static final int LENGTH_FIELD_START_INDEX = START_CODE_END_INDEX;
    public static final int LENGTH_FIELD_LENGTH_7878 = 1;
    public static final int LENGTH_FIELD_LENGTH_7979 = 2;

    public static final int COMM_LENGTH = 1;
    public static final String COMM_KEY = "command";
    public static final AttributeKey<ByteBuf> COMM_ATTR_KEY = AttributeKey.valueOf(COMM_KEY);

    public static final String BODY_START_INDEX_KEY = "bodyStartIndex";
    public static final AttributeKey<Integer> BODY_START_INDEX_ATTR_KEY = AttributeKey.valueOf(BODY_START_INDEX_KEY);

    public static final int COMM_START_INDEX_7878 = LENGTH_FIELD_START_INDEX + LENGTH_FIELD_LENGTH_7878;
    public static final int COMM_START_INDEX_7979 = LENGTH_FIELD_START_INDEX + LENGTH_FIELD_LENGTH_7979;

    public static final int CRC_START_INDEX = 2;
    public static final int CRC_END_INDEX = -4;
    public static final int CRC_FIELD_START_INDEX = CRC_END_INDEX;

    public static final int SN_START_INDEX = -6;
    public static final int SN_LENGTH = 2;
    public static final int SN_END_INDEX = SN_START_INDEX + SN_LENGTH;
    public static final String SN_KEY = "serialNumber";
    public static final AttributeKey<ByteBuf> SN_ATTR_KEY = AttributeKey.valueOf(SN_KEY);

    /** 登陆包 */
    public static final short LOGIN_COMM = 0x01;
    /** 心跳包 */
    public static final short HEART_BEAT_COMM = 0x13;
    /** GPS定位包 */
    public static final short GPS_POSITION_COMM = 0x22;
    /** GPS报警包 */
    public static final short GPS_ALARM_COMM = 0x26;
    /** 终端在线指令回复 */
    public static final short REPLY_COMM = 0x21;
    /** 终端在线指令回复（旧版本） */
    public static final short OLD_REPLY_COMM = 0x15;
    /** GPS定位包（UTC,4G基站数据） */
    public static final short GPS_LBS_POSITION_COMM = 0xA0;
    /**  4G LBS 多基站扩展信息包 */
    public static final short LBS_POSITION_COMM = 0xA1;

    /** 在线指令 */
    public static final short DIRECTIVE_COMM = 0x80;
    public static final ByteBuf DIRECTIVE_COMM_BYTE_BUF = Unpooled.buffer().writeByte(DIRECTIVE_COMM);

    /** 电压等级与电量百分比对应关系 */
    public static final String[] POWER_LEVEL_MAP = {"0", "1", "5", "15", "40", "70", "100"};
}
