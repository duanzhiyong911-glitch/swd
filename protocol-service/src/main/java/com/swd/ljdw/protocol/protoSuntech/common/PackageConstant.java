package com.swd.ljdw.protocol.protoSuntech.common;

import com.swd.ljdw.protocol.constant.ImeiHead;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/5/5
 */
public class PackageConstant {
    /** String格式报文起止标识 */
    public static final String START_SYMBOL = "ST300";
    public static final String END_SYMBOL = String.valueOf('\r');
    public static final ByteBuf START_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(START_SYMBOL.getBytes(StandardCharsets.UTF_8));
    public static final ByteBuf END_SYMBOL_BYTE_BUF = Unpooled.copiedBuffer(END_SYMBOL.getBytes(StandardCharsets.UTF_8));

    /** Zip格式报文起止标识 */
    public static final byte START_SYMBOL_ZIP = 0x02;
    public static final byte END_SYMBOL_ZIP = 0x03;
    public static final ByteBuf START_SYMBOL_ZIP_BYTE_BUF = Unpooled.copiedBuffer(new byte[]{START_SYMBOL_ZIP});
    public static final ByteBuf END_SYMBOL_ZIP_BYTE_BUF = Unpooled.copiedBuffer(new byte[]{END_SYMBOL_ZIP});

    /** Status Report */
    public static final String STATUS_REPORT = "STT";
    public static final byte STATUS_REPORT_ZIP = 0x10;
    /** Emergency Report */
    public static final String EMERGENCY_REPORT = "EMG";
    public static final byte EMERGENCY_REPORT_ZIP = 0x11;
    /** Event Report */
    public static final String EVENT_REPORT = "EVT";
    public static final byte EVENT_REPORT_ZIP = 0x12;
    /** Alert Report */
    public static final String ALERT_REPORT = "ALT";
    public static final byte ALERT_REPORT_ZIP = 0x13;
    /** Keep-Alive Report */
    public static final String KEEP_ALIVE_REPORT = "ALV";
    public static final byte KEEP_ALIVE_REPORT_ZIP = 0x14;

    /** 指令命令字 */
    public static final String CMD = "CMD";
    /** 指令版本 */
    public static final String CMD_VER = "02";

    /* String格式报文 */
    public static final int HDR_INDEX = 0;

    /** 命令字开始字节下标 */
    public static final int COMM_START_INDEX = 5;
    public static final int COMM_START_LENGTH = 3;

    /* Zip格式报文 */
    /** STX */
    public static final int STX_INDEX_ZIP = 0;
    public static final int STX_LENGTH_ZIP = 1;
    /** PKT_LEN */
    public static final int PKT_LEN_INDEX_ZIP = STX_INDEX_ZIP + STX_LENGTH_ZIP;
    public static final int PKT_LEN_LENGTH_ZIP = 2;
    /** HDR */
    public static final int HDR_INDEX_ZIP = PKT_LEN_INDEX_ZIP + PKT_LEN_LENGTH_ZIP;
    public static final int HDR_LENGTH_ZIP = 1;
    /** DEV_ID */
    public static final int DEV_ID_INDEX_ZIP = HDR_INDEX_ZIP + HDR_LENGTH_ZIP;
    public static final int DEV_ID_LENGTH_ZIP = 5;
    /** ETX */
    public static final int ETX_LENGTH_ZIP = 1;
    public static final long DOWN_FLOW_ID = 0L;


    /**
     * 获取Zip格式报文的imei
     * @param in 报文
     * @return imei
     */
    public static String getImeiZip(ByteBuf in) {
        ByteBuf devIdByteBuf = null;
        try {
            devIdByteBuf = Unpooled.buffer(PackageConstant.DEV_ID_LENGTH_ZIP);
            in.getBytes(PackageConstant.DEV_ID_INDEX_ZIP, devIdByteBuf);
            String devId = ByteBufUtil.hexDump(devIdByteBuf);
            return PackageConstant.deviceIdToImeiZip(devId);
        } finally {
            ReferenceCountUtil.release(devIdByteBuf);
        }
    }

    /**
     * 获取Zip格式报文的浮点数
     * @param in 报文
     * @param index 报文中浮点数起始下标
     * @param length 报文中浮点数总字节数
     * @param intLength 报文中整数部分字节数
     * @return 浮点数
     */
    public static BigDecimal getBigDecimalZip(ByteBuf in, int index, int length, int intLength) {
        ByteBuf byteBuf = null;
        try {
            byteBuf = Unpooled.buffer(length);
            in.getBytes(index, byteBuf);
            byte[] intBytes = new byte[intLength];
            byteBuf.readBytes(intBytes);
            String intStr = Objects.toString(BitOperator.byteToInteger(intBytes));
            String decimalStr = ByteBufUtil.hexDump(byteBuf);
            return new BigDecimal(intStr + PacketShare.DOT + decimalStr);
        } finally {
            ReferenceCountUtil.release(byteBuf);
        }
    }

    /**
     * 设备id转imei
     *
     * @param deviceId 设备id
     * @return imei
     */
    public static String deviceIdToImei(String deviceId) {
        return ImeiHead.SUNTECH_START + deviceId + ImeiHead.SUNTECH_END;
    }

    /**
     * 设备id转imei
     *
     * @param deviceId 设备id
     * @return imei
     */
    public static String deviceIdToImeiZip(String deviceId) {
        return ImeiHead.SUNTECH_START + deviceId;
    }

    /**
     * imei转设备id
     *
     * @param imei imei
     * @return 设备id
     */
    public static String imeiToDeviceId(String imei) {
        return imei.substring(ImeiHead.SUNTECH_START.length(), imei.length() - ImeiHead.SUNTECH_END.length());
    }

    /**
     * 分隔String格式报文
     * @param msg 报文
     * @return 分隔结果
     */
    public static String[] splitStrMsg(String msg) {
        return msg.substring(0, msg.length() - 1).split(PacketShare.SEMICOLON);
    }
}
